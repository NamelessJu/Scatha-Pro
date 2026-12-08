package namelessju.scathapro.files.framework;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.events.framework.DataEvent;
import namelessju.scathapro.events.framework.ScathaProEvent;
import namelessju.scathapro.miscellaneous.IteratorWrapperImmutable;
import namelessju.scathapro.util.JsonUtil;
import namelessju.scathapro.util.TextUtil;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

@NullMarked
@SuppressWarnings("unused")
public abstract class JsonFile<F extends JsonFile<F, V>, V extends JsonFile.JsonValue> extends ScathaProFile
{
    public final V root;
    public boolean prettyPrintEnabled;
    public boolean savesDefaultValues = false;
    public @Nullable BiConsumer<@Nullable JsonElement, F> postLoadConsumer = null;

    public JsonFile(ScathaPro scathaPro, File file, boolean prettyPrintEnabled)
    {
        super(scathaPro, file);
        this.root = initializeRoot();
        this.prettyPrintEnabled = prettyPrintEnabled;
    }

    protected abstract F self();

    protected abstract V initializeRoot();

    @Override
    protected void deserialize(@Nullable String content)
    {
        if (content != null)
        {
            JsonElement jsonElement = JsonUtil.parseJson(content);
            root.loadFromJson(jsonElement);
            if (postLoadConsumer != null) postLoadConsumer.accept(jsonElement, self());
        }
        else reset();
    }

    @Override
    protected String serialize()
    {
        JsonElement json = root.getAsJson(this);
        return JsonUtil.toString(json, prettyPrintEnabled);
    }

    public void reset()
    {
        root.reset();
    }



    public interface JsonValue
    {
        void reset();
        boolean hasValue();

        /**
         * Sets the value from a JsonElement.<br>
         * If the JsonElement doesn't represent a valid value for this JsonValue, the value gets reset.
         */
        void loadFromJson(@Nullable JsonElement jsonElement);
        JsonElement getAsJson(JsonFile<?, ?> jsonFile);

        interface Serializer<T, S extends JsonElement>
        {
            @Nullable T jsonToValue(S jsonElement);
            S valueToJson(T value);
        }

        static <T, S extends ScathaProEvent<T>> @Nullable S handleNullableEventRemoveListener(@Nullable S event, T listener)
        {
            if (event == null) return null;
            event.removeListener(listener);
            if (event.getListenerCount() <= 0) return null;
            return event;
        }
    }

    public abstract static class StringPrimitiveSerializer<T> implements JsonValue.Serializer<T, JsonPrimitive>
    {
        @Override
        public @Nullable T jsonToValue(JsonPrimitive jsonPrimitive)
        {
            if (jsonPrimitive.isString())
            {
                return stringToValue(jsonPrimitive.getAsString());
            }
            return null;
        }

        @Override
        public JsonPrimitive valueToJson(T value)
        {
            return new JsonPrimitive(valueToString(value));
        }

        public abstract @Nullable T stringToValue(String string);

        public abstract String valueToString(T value);
    }

    public static class ObjectValue implements JsonValue
    {
        private final List<ChildValue> childValues = new ArrayList<>();

        public <T extends JsonValue> T addValue(String path, T value)
        {
            Objects.requireNonNull(path);
            Objects.requireNonNull(value);
            childValues.add(new ChildValue(path, value));
            return value;
        }

        public <T> PrimitiveValueNullable<T> addPrimitiveNullable(String path, Serializer<T, JsonPrimitive> serializer)
        {
            return addValue(path, new PrimitiveValueNullable<>(serializer));
        }

        public <T> PrimitiveValueWithDefault<T> addPrimitiveWithDefault(String path, Serializer<T, JsonPrimitive> serializer, T defaultValue)
        {
            return addValue(path, new PrimitiveValueWithDefault<>(serializer, defaultValue));
        }

        /**
         * Convenience method to add a boolean with a default value
         */
        public BooleanValue addBoolean(String path, boolean defaultValue)
        {
            return addValue(path, new BooleanValue(defaultValue));
        }

        @Override
        public void reset()
        {
            for (ChildValue child : childValues) child.jsonValue.reset();
        }

        @Override
        public boolean hasValue()
        {
            for (ChildValue child : childValues)
            {
                if (child.jsonValue.hasValue()) return true;
            }
            return false;
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            JsonObject jsonObject = jsonElement instanceof JsonObject ? jsonElement.getAsJsonObject() : null;
            for (ChildValue child : childValues)
            {
                if (jsonObject != null)
                {
                    child.jsonValue.loadFromJson(JsonUtil.getJsonElement(jsonObject, child.path));
                }
                else child.jsonValue.reset();
            }
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            JsonObject jsonObject = new JsonObject();
            for (ChildValue child : childValues)
            {
                if (child.jsonValue.hasValue() || jsonFile.savesDefaultValues)
                {
                    JsonUtil.set(jsonObject, child.path, child.jsonValue.getAsJson(jsonFile));
                }
            }
            return jsonObject;
        }

        public void visit(BiConsumer<String, JsonValue> valueConsumer)
        {
            visit(null, valueConsumer);
        }

        private void visit(@Nullable String currentPath, BiConsumer<String, JsonValue> valueConsumer)
        {
            for (ChildValue childValue : childValues)
            {
                String fullPath = currentPath != null
                    ? currentPath + "." + childValue.path
                    : childValue.path;
                if (childValue.jsonValue instanceof ObjectValue objectValue)
                {
                    objectValue.visit(fullPath, valueConsumer);
                }
                else valueConsumer.accept(fullPath, childValue.jsonValue);
            }
        }

        private record ChildValue(String path, JsonValue jsonValue) {}
    }

    public abstract static class ArrayValue<T> implements JsonValue, ValueWithEvents, Iterable<T>
    {
        private final ArrayList<T> list = new ArrayList<>();

        private @Nullable DataEvent<T> onEntryAddedEvent = null;
        private @Nullable DataEvent<T> onEntryRemovedEvent = null;

        public T get(int index)
        {
            return list.get(index);
        }

        public void add(T value)
        {
            list.add(value);
            if (onEntryAddedEvent != null) onEntryAddedEvent.trigger(value);
        }

        public T remove(int index)
        {
            T value = list.remove(index);
            if (onEntryRemovedEvent != null) onEntryRemovedEvent.trigger(value);
            return value;
        }

        public boolean remove(T value)
        {
            if (list.remove(value))
            {
                if (onEntryRemovedEvent != null) onEntryRemovedEvent.trigger(value);
                return true;
            }
            return false;
        }

        public int size()
        {
            return list.size();
        }

        public boolean contains(T value)
        {
            return list.contains(value);
        }

        @Override
        public void reset()
        {
            if (onEntryRemovedEvent != null)
            {
                for (T value : this) onEntryRemovedEvent.trigger(value);
            }
            list.clear();
        }

        @Override
        public boolean hasValue()
        {
            return !list.isEmpty();
        }

        @Override
        public Iterator<T> iterator()
        {
            return new IteratorWrapperImmutable<>(list.iterator());
        }

        public void onEntryAdded(DataEvent.Listener<T> listener, boolean triggerOnExistingEntries)
        {
            if (onEntryAddedEvent == null) onEntryAddedEvent = new DataEvent<>();
            onEntryAddedEvent.addListener(listener);
            if (triggerOnExistingEntries) for (T entry : this) listener.onTriggered(entry);
        }

        public void removeOnEntryAdded(DataEvent.Listener<T> listener)
        {
            onEntryAddedEvent = JsonValue.handleNullableEventRemoveListener(onEntryAddedEvent, listener);
        }

        public void onEntryRemoved(DataEvent.Listener<T> listener)
        {
            if (onEntryRemovedEvent == null) onEntryRemovedEvent = new DataEvent<>();
            onEntryRemovedEvent.addListener(listener);
        }

        public void removeOnEntryRemoved(DataEvent.Listener<T> listener)
        {
            onEntryRemovedEvent = JsonValue.handleNullableEventRemoveListener(onEntryRemovedEvent, listener);
        }

        @Override
        public void clearAllListeners()
        {
            onEntryAddedEvent = null;
            onEntryRemovedEvent = null;
        }
    }

    public static class JsonValueArrayValue<T extends JsonValue> extends ArrayValue<T>
    {
        private final Supplier<T> valueFactory;

        public JsonValueArrayValue(Supplier<T> valueFactory)
        {
            this.valueFactory = Objects.requireNonNull(valueFactory);
        }

        @Override
        public boolean hasValue()
        {
            if (!super.hasValue()) return false;
            for (T entry : this)
            {
                if (entry.hasValue()) return true;
            }
            return false;
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            reset();

            if (jsonElement instanceof JsonArray jsonArray)
            {
                for (JsonElement childJsonElement : jsonArray)
                {
                    T child = valueFactory.get();
                    add(child);
                    child.loadFromJson(childJsonElement);
                }
            }
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            JsonArray array = new JsonArray();
            for (T element : this)
            {
                if (element.hasValue() || jsonFile.savesDefaultValues)
                {
                    array.add(element.getAsJson(jsonFile));
                }
            }
            return array;
        }
    }

    public static class GenericArrayValue<T> extends ArrayValue<T>
    {
        private final Serializer<T, JsonElement> valueSerializer;

        public GenericArrayValue(Serializer<T, JsonElement> valueSerializer)
        {
            this.valueSerializer = Objects.requireNonNull(valueSerializer);
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            reset();

            if (jsonElement instanceof JsonArray jsonArray)
            {
                for (JsonElement childJsonElement : jsonArray)
                {
                    T value = valueSerializer.jsonToValue(childJsonElement);
                    if (value == null) continue;
                    add(value);
                }
            }
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            JsonArray array = new JsonArray();
            for (T child : this)
            {
                array.add(valueSerializer.valueToJson(child));
            }
            return array;
        }
    }

    public abstract static class PrimitiveValue<T, S extends PrimitiveValue<T, S>> implements JsonValue, ValueWithEvents
    {
        protected final Serializer<T, JsonPrimitive> serializer;
        protected @Nullable T value = null;

        private @Nullable DataEvent<S> onValueChangedEvent = null;

        public PrimitiveValue(Serializer<T, JsonPrimitive> serializer)
        {
            this.serializer = serializer;
        }

        public Optional<@Nullable T> getOptional()
        {
            return Optional.ofNullable(value);
        }

        @Contract(pure = true)
        public T getOr(T nullReplacement)
        {
            return value != null ? value : nullReplacement;
        }

        @SuppressWarnings("unchecked")
        public void set(@Nullable T value)
        {
            T valueBefore = this.value;
            this.value = value;
            if (onValueChangedEvent != null && !Objects.equals(this.value, valueBefore))
            {
                onValueChangedEvent.trigger((S) this);
            }
        }

        @Override
        public void reset()
        {
            set(null);
        }

        @Override
        public boolean hasValue()
        {
            return value != null;
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            if (jsonElement instanceof JsonPrimitive jsonPrimitive)
            {
                set(serializer.jsonToValue(jsonPrimitive));
            }
            else reset();
        }

        public void onValueChanged(DataEvent.Listener<S> listener)
        {
            if (onValueChangedEvent == null) onValueChangedEvent = new DataEvent<>();
            onValueChangedEvent.addListener(listener);
        }

        public void removeOnValueChanged(DataEvent.Listener<S> listener)
        {
            onValueChangedEvent = JsonValue.handleNullableEventRemoveListener(onValueChangedEvent, listener);
        }

        @Override
        public void clearAllListeners()
        {
            onValueChangedEvent = null;
        }
    }

    public static class PrimitiveValueNullable<T> extends PrimitiveValue<T, PrimitiveValueNullable<T>>
    {
        public PrimitiveValueNullable(Serializer<T, JsonPrimitive> serializer)
        {
            super(serializer);
        }

        /**
         * Returns the value - may be null!
         */
        @Contract(pure = true)
        public @Nullable T get()
        {
            return value;
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            T currentValue = get();
            if (currentValue == null) return JsonNull.INSTANCE;
            return serializer.valueToJson(currentValue);
        }
    }

    public static class PrimitiveValueWithDefault<T> extends PrimitiveValue<T, PrimitiveValueWithDefault<T>>
    {
        public final T defaultValue;

        public PrimitiveValueWithDefault(Serializer<T, JsonPrimitive> serializer, T defaultValue)
        {
            super(serializer);
            this.defaultValue = defaultValue;
        }

        /**
         * Returns the current value if one is set, otherwise returns the default value
         */
        @Contract(pure = true)
        public T get()
        {
            if (value == null) return defaultValue;
            return value;
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            return serializer.valueToJson(get());
        }
    }

    public static StringPrimitiveSerializer<String> STRING_SERIALIZER = new StringPrimitiveSerializer<>()
    {
        @Override
        public String stringToValue(String string)
        {
            return string;
        }

        @Override
        public String valueToString(String value)
        {
            return value;
        }
    };

    public static JsonValue.Serializer<Boolean, JsonPrimitive> BOOLEAN_SERIALIZER = new JsonValue.Serializer<>()
    {
        @Override
        public @Nullable Boolean jsonToValue(JsonPrimitive jsonPrimitive)
        {
            if (jsonPrimitive.isBoolean()) return jsonPrimitive.getAsBoolean();
            return null;
        }

        @Override
        public JsonPrimitive valueToJson(Boolean value)
        {
            return new JsonPrimitive(value);
        }
    };

    /**
     * Convenience class representing a boolean with a default value
     */
    public static class BooleanValue extends PrimitiveValueWithDefault<Boolean>
    {
        public BooleanValue(boolean defaultValue)
        {
            super(BOOLEAN_SERIALIZER, defaultValue);
        }
    }

    public static abstract class NumberSerializer<T extends Number> implements JsonValue.Serializer<T, JsonPrimitive>
    {
        @Override
        public final @Nullable T jsonToValue(JsonPrimitive jsonPrimitive)
        {
            if (jsonPrimitive.isNumber()) return getNumberFromJsonPrimitive(jsonPrimitive);
            return null;
        }

        protected abstract T getNumberFromJsonPrimitive(JsonPrimitive jsonPrimitive);

        @Override
        public final JsonPrimitive valueToJson(T value)
        {
            return new JsonPrimitive(onSerializeValue(value));
        }

        protected T onSerializeValue(T value)
        {
            return value;
        }
    }

    public static final JsonValue.Serializer<Integer, JsonPrimitive> INTEGER_SERIALIZER = new NumberSerializer<>()
    {
        @Override
        protected Integer getNumberFromJsonPrimitive(JsonPrimitive jsonPrimitive)
        {
            return jsonPrimitive.getAsInt();
        }
    };

    public static final JsonValue.Serializer<Long, JsonPrimitive> LONG_SERIALIZER = new NumberSerializer<>()
    {
        @Override
        protected Long getNumberFromJsonPrimitive(JsonPrimitive jsonPrimitive)
        {
            return jsonPrimitive.getAsLong();
        }
    };

    public static final JsonValue.Serializer<Float, JsonPrimitive> FLOAT_SERIALIZER = new NumberSerializer<>()
    {
        // Floats get rounded to this accuracy to prevent values like 0.789999996
        private static final float MAX_ACCURACY = 0.000001f;

        @Override
        protected Float getNumberFromJsonPrimitive(JsonPrimitive jsonPrimitive)
        {
            return jsonPrimitive.getAsFloat();
        }

        @Override
        protected Float onSerializeValue(Float value)
        {
            return (float) (Math.round((double) value / MAX_ACCURACY) * (double) MAX_ACCURACY);
        }
    };

    public static final StringPrimitiveSerializer<UUID> UUID_SERIALIZER = new StringPrimitiveSerializer<>()
    {
        @Override
        public UUID stringToValue(String string)
        {
            return TextUtil.parseUUID(string);
        }

        @Override
        public String valueToString(UUID value)
        {
            return value.toString();
        }
    };

    public static class EnumSerializer<T extends Enum<T>> extends StringPrimitiveSerializer<T>
    {
        private final Class<T> type;

        public EnumSerializer(Class<T> type)
        {
            this.type = Objects.requireNonNull(type);
        }

        public @Nullable T stringToValue(String string)
        {
            if (!string.isEmpty())
            {
                try
                {
                    return Enum.valueOf(type, string);
                }
                catch (Exception ignored) {}
            }
            return null;
        }

        public String valueToString(T value)
        {
            return value.name();
        }
    }

    public record ObjectChildSerializer<T>(String path, JsonValue.Serializer<T, JsonPrimitive> serializer)
    {
        public @Nullable T deserialize(JsonObject jsonObject)
        {
            JsonPrimitive jsonPrimitive = JsonUtil.getJsonPrimitive(jsonObject, path);
            if (jsonPrimitive == null) return null;
            return serializer.jsonToValue(jsonPrimitive);
        }

        public void serialize(JsonObject jsonObject, T value)
        {
            JsonUtil.set(jsonObject, path, serializer.valueToJson(value));
        }
    }

    public static class MinMaxValue<T extends Comparable<T>> implements JsonValue, ValueWithEvents
    {
        private final T defaultMin;
        private final T defaultMax;
        private final Serializer<T, JsonPrimitive> serializer;
        private @Nullable T min;
        private @Nullable T max;

        private @Nullable DataEvent<MinMaxValue<T>> valueChangedEvent = null;
        private @Nullable DataEvent<MinMaxValue<T>> minClampedEvent = null;
        private @Nullable DataEvent<MinMaxValue<T>> maxClampedEvent = null;

        public MinMaxValue(T defaultMin, T defaultMax, Serializer<T, JsonPrimitive> serializer)
        {
            if (defaultMax.compareTo(defaultMin) < 0) throw new IllegalStateException("MinMaxValue defaultMax cannot be less than defaultMin");
            this.defaultMin = defaultMin;
            this.defaultMax = defaultMax;
            this.serializer = serializer;
        }

        public T min()
        {
            return min != null ? min : defaultMin;
        }

        public void setMin(T min)
        {
            this.min = min;
            if (max().compareTo(min) < 0)
            {
                this.max = min;
                if (maxClampedEvent != null) maxClampedEvent.trigger(this);
            }
            if (valueChangedEvent != null) valueChangedEvent.trigger(this);
        }

        public T max()
        {
            return max != null ? max : defaultMax;
        }

        public void setMax(T max)
        {
            this.max = max;
            if (min().compareTo(max) > 0)
            {
                this.min = max;
                if (minClampedEvent != null) minClampedEvent.trigger(this);
            }
            if (valueChangedEvent != null) valueChangedEvent.trigger(this);
        }

        @Override
        public boolean hasValue()
        {
            return min != null || max != null;
        }

        @Override
        public void reset()
        {
            min = null;
            max = null;
            if (valueChangedEvent != null) valueChangedEvent.trigger(this);
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            reset();
            if (jsonElement instanceof JsonObject jsonObject)
            {
                // parse max before min so min takes priority (max clamped if necessary)
                if (jsonObject.get("max") instanceof JsonPrimitive maxPrimitive)
                {
                    T value = serializer.jsonToValue(maxPrimitive);
                    if (value != null) setMax(value);
                }
                if (jsonObject.get("min") instanceof JsonPrimitive minPrimitive)
                {
                    T value = serializer.jsonToValue(minPrimitive);
                    if (value != null) setMin(value);
                }
            }
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            JsonObject object = new JsonObject();
            if (min != null) object.add("min", serializer.valueToJson(min));
            if (max != null) object.add("max", serializer.valueToJson(max));
            return object;
        }

        public void onValueChanged(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            if (valueChangedEvent == null) valueChangedEvent = new DataEvent<>();
            valueChangedEvent.addListener(listener);
        }

        public void removeOnValueChanged(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            valueChangedEvent = JsonValue.handleNullableEventRemoveListener(valueChangedEvent, listener);
        }

        public void onMinClamped(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            if (minClampedEvent == null) minClampedEvent = new DataEvent<>();
            minClampedEvent.addListener(listener);
        }

        public void removeOnMinClamped(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            minClampedEvent = JsonValue.handleNullableEventRemoveListener(minClampedEvent, listener);
        }

        public void onMaxClamped(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            if (maxClampedEvent == null) maxClampedEvent = new DataEvent<>();
            maxClampedEvent.addListener(listener);
        }

        public void removeOnMaxClamped(DataEvent.Listener<MinMaxValue<T>> listener)
        {
            maxClampedEvent = JsonValue.handleNullableEventRemoveListener(maxClampedEvent, listener);
        }

        @Override
        public void clearAllListeners()
        {
            valueChangedEvent = null;
            minClampedEvent = null;
            maxClampedEvent = null;
        }
    }

    public interface ValueWithEvents
    {
        void clearAllListeners();
    }
}
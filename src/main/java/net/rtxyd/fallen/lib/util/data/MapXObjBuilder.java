package net.rtxyd.fallen.lib.util.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class MapXObjBuilder {

    public static <T> MapXObj<String, T> create(Function<MapperBuilder<String, T>, MapXObj<String, T>> function) {
        return function.apply(new MapperBuilder<>());
    }

    private static <K, I, P, R> R append(
            List<Deserializer<K>> deserializers,
            List<Serializer<I, K>> serializers,
            K key,
            Function<I, P> getter,
            Function<Map<K, Object>, P> mapReader,
            BiFunction<List<Deserializer<K>>, List<Serializer<I, K>>, R> builderFactory
    ) {
        List<Deserializer<K>> ds = new ArrayList<>(deserializers);
        List<Serializer<I, K>> ss = new ArrayList<>(serializers);

        ds.add(new Deserializer<>(mapReader::apply));
        ss.add(new Serializer<>(key, getter::apply));

        return builderFactory.apply(ds, ss);
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object o) {
        return (T) o;
    }

    @FunctionalInterface
    public interface Ctor1<P1, I> {
        I create(P1 p1);
    }

    @FunctionalInterface
    public interface Ctor2<P1, P2, I> {
        I create(P1 p1, P2 p2);
    }

    @FunctionalInterface
    public interface Ctor3<P1, P2, P3, I> {
        I create(P1 p1, P2 p2, P3 p3);
    }

    @FunctionalInterface
    public interface Ctor4<P1, P2, P3, P4, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4);
    }

    @FunctionalInterface
    public interface Ctor5<P1, P2, P3, P4, P5, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5);
    }

    @FunctionalInterface
    public interface Ctor6<P1, P2, P3, P4, P5, P6, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6);
    }

    @FunctionalInterface
    public interface Ctor7<P1, P2, P3, P4, P5, P6, P7, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7);
    }

    @FunctionalInterface
    public interface Ctor8<P1, P2, P3, P4, P5, P6, P7, P8, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8);
    }

    @FunctionalInterface
    public interface Ctor9<P1, P2, P3, P4, P5, P6, P7, P8, P9, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8, P9 p9);
    }

    @FunctionalInterface
    public interface Ctor10<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8, P9 p9, P10 p10);
    }

    @FunctionalInterface
    public interface Ctor11<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8, P9 p9, P10 p10, P11 p11);
    }

    @FunctionalInterface
    public interface Ctor12<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8, P9 p9, P10 p10, P11 p11, P12 p12);
    }

    @FunctionalInterface
    public interface Ctor13<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, P13, I> {
        I create(P1 p1, P2 p2, P3 p3, P4 p4, P5 p5, P6 p6, P7 p7, P8 p8, P9 p9, P10 p10, P11 p11, P12 p12, P13 p13);
    }

    public static class FiledEntry<K, I, P, R> {
        private final K key;

        private final Function<Function<Map<K, Object>, P>, R> factory;

        public FiledEntry(K key, Function<Function<Map<K, Object>, P>, R> factory) {
            this.key = key;
            this.factory = factory;
        }

        public R byKeyDecode() {
            Function<Map<K, Object>, P> func = a -> cast(a.get(key));
            return factory.apply(func);
        }
        public R customDecode(Function<Map<K, Object>, P> decoder) {
            return factory.apply(decoder);
        }
    }

    public static class DeserializerEntry<K, I, P, R> {
        private final Function<I, P> getter;
        private final Function<Function<Map<K, Object>, P>, R> factory;

        public DeserializerEntry(Function<I, P> getter, Function<Function<Map<K, Object>, P>, R> factory) {
            this.getter = getter;
            this.factory = factory;
        }

        public R deserializer(Function<Map<K, Object>, P> decoder) {
            return factory.apply(decoder);
        }
    }

    public static class MapperBuilder<K, I> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder() {
            this(List.of(), List.of());
        }

        private MapperBuilder(List<Deserializer<K>> deserializers, List<Serializer<I, K>> serializers) {
            this.deserializers = List.copyOf(deserializers);
            this.serializers = List.copyOf(serializers);
        }

        public <P1> FiledEntry<K, I, P1, MapperBuilder1<K, I, P1>> field(K key, Function<I, P1> getter) {
            return new FiledEntry<>(key,  decoder ->
                    append(deserializers, serializers, key, getter, decoder, MapperBuilder1::new));
        }
    }

    public static class MapperBuilder1<K, I, P1> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder1(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P2> FiledEntry<K, I, P2, MapperBuilder2<K, I, P1, P2>> field(K key, Function<I, P2> getter) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, getter, d, MapperBuilder2::new));
        }


        public MapXObj<K, I> apply(Ctor1<P1, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(cast(objects[0])));
        }
    }

    public static class MapperBuilder2<K, I, P1, P2> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder2(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P3> FiledEntry<K, I, P3, MapperBuilder3<K, I, P1, P2, P3>> field(K key, Function<I, P3> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder3::new));
        }


        public MapXObj<K, I> apply(Ctor2<P1, P2, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(cast(objects[0]), cast(objects[1])));
        }
    }

    public static class MapperBuilder3<K, I, P1, P2, P3> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder3(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P4> FiledEntry<K, I, P4, MapperBuilder4<K, I, P1, P2, P3, P4>> field(K key, Function<I, P4> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder4::new));
        }


        public MapXObj<K, I> apply(Ctor3<P1, P2, P3, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2])));
        }
    }

    public static class MapperBuilder4<K, I, P1, P2, P3, P4> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder4(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P5> FiledEntry<K, I, P5, MapperBuilder5<K, I, P1, P2, P3, P4, P5>> field(K key, Function<I, P5> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder5::new));
        }


        public MapXObj<K, I> apply(Ctor4<P1, P2, P3, P4, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]),
                            cast(objects[2]), cast(objects[3])));
        }
    }

    public static class MapperBuilder5<K, I, P1, P2, P3, P4, P5> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder5(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P6> FiledEntry<K, I, P6, MapperBuilder6<K, I, P1, P2, P3, P4, P5, P6>> field(K key, Function<I, P6> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder6::new));
        }


        public MapXObj<K, I> apply(Ctor5<P1, P2, P3, P4, P5, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4])));
        }
    }

    public static class MapperBuilder6<K, I, P1, P2, P3, P4, P5, P6> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder6(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P7> FiledEntry<K, I, P7, MapperBuilder7<K, I, P1, P2, P3, P4, P5, P6, P7>> field(K key, Function<I, P7> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder7::new));
        }


        public MapXObj<K, I> apply(Ctor6<P1, P2, P3, P4, P5, P6, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5])));
        }
    }

    public static class MapperBuilder7<K, I, P1, P2, P3, P4, P5, P6, P7> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder7(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P8> FiledEntry<K, I, P8, MapperBuilder8<K, I, P1, P2, P3, P4, P5, P6, P7, P8>> field(K key, Function<I, P8> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder8::new));
        }


        public MapXObj<K, I> apply(Ctor7<P1, P2, P3, P4, P5, P6, P7, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6])));
        }
    }

    public static class MapperBuilder8<K, I, P1, P2, P3, P4, P5, P6, P7, P8> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder8(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P9> FiledEntry<K, I, P9, MapperBuilder9<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9>> field(K key, Function<I, P9> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder9::new));
        }


        public MapXObj<K, I> apply(Ctor8<P1, P2, P3, P4, P5, P6, P7, P8, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7])));
        }
    }

    public static class MapperBuilder9<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder9(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P10> FiledEntry<K, I, P10, MapperBuilder10<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10>> field(K key, Function<I, P10> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder10::new));
        }


        public MapXObj<K, I> apply(Ctor9<P1, P2, P3, P4, P5, P6, P7, P8, P9, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7]), cast(objects[8])));
        }
    }

    public static class MapperBuilder10<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder10(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P11> FiledEntry<K, I, P11, MapperBuilder11<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11>> field(K key, Function<I, P11> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder11::new));
        }


        public MapXObj<K, I> apply(Ctor10<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7]), cast(objects[8]),
                            cast(objects[9])));
        }
    }

    public static class MapperBuilder11<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder11(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P12> FiledEntry<K, I, P12, MapperBuilder12<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12>> field(K key, Function<I, P12> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder12::new));
        }


        public MapXObj<K, I> apply(Ctor11<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7]), cast(objects[8]),
                            cast(objects[9]), cast(objects[10])));
        }
    }

    public static class MapperBuilder12<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder12(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }

        public <P13> FiledEntry<K, I, P13, MapperBuilder13<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, P13>> field(K key, Function<I, P13> g) {
            return new FiledEntry<>(key, d ->
                    append(deserializers, serializers, key, g, d, MapperBuilder13::new));
        }


        public MapXObj<K, I> apply(Ctor12<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7]), cast(objects[8]),
                            cast(objects[9]), cast(objects[10]), cast(objects[11])));
        }
    }

    public static class MapperBuilder13<K, I, P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, P13> {
        private final List<Deserializer<K>> deserializers;
        private final List<Serializer<I, K>> serializers;

        public MapperBuilder13(List<Deserializer<K>> d, List<Serializer<I, K>> s) {
            this.deserializers = List.copyOf(d);
            this.serializers = List.copyOf(s);
        }


        public MapXObj<K, I> apply(Ctor13<P1, P2, P3, P4, P5, P6, P7, P8, P9, P10, P11, P12, P13, I> ctor) {
            return new MapXObj<>(deserializers, serializers,
                    objects -> ctor.create(
                            cast(objects[0]), cast(objects[1]), cast(objects[2]),
                            cast(objects[3]), cast(objects[4]), cast(objects[5]),
                            cast(objects[6]), cast(objects[7]), cast(objects[8]),
                            cast(objects[9]), cast(objects[10]), cast(objects[11]),
                            cast(objects[12])));
        }
    }
}

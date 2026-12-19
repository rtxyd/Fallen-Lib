package net.rtxyd.fallen.lib.util.data;

public interface XMapper<D, V> extends Reader<D, V>, Writer<V, D> {

    default <R> XMapper<R, V> map(Writer<D, R> writer, Reader<R, D> reader) {
        return new XMapper<>() {
            @Override
            public V read(R data) {
                return XMapper.this.read(reader.read(data));
            }

            @Override
            public R write(V value) {
                return writer.write(XMapper.this.write(value));
            }
        };
    }
}
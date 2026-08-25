package de.dafuqs.starryskies.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.function.Supplier;

/**
 * A codec that defers the construction of its delegate until first use.
 * Needed because custom Forge registries are only created after the mod loading
 * events that reference the codecs have fired.
 */
public class LazyCodec<T> implements Codec<T> {

	private final Supplier<Codec<T>> supplier;
	private volatile Codec<T> delegate;

	public LazyCodec(Supplier<Codec<T>> supplier) {
		this.supplier = supplier;
	}

	private Codec<T> codec() {
		Codec<T> codec = this.delegate;
		if (codec == null) {
			synchronized (this) {
				codec = this.delegate;
				if (codec == null) {
					codec = this.supplier.get();
					this.delegate = codec;
				}
			}
		}
		return codec;
	}

	@Override
	public <T2> DataResult<Pair<T, T2>> decode(DynamicOps<T2> ops, T2 input) {
		return this.codec().decode(ops, input);
	}

	@Override
	public <T2> DataResult<T2> encode(T input, DynamicOps<T2> ops, T2 prefix) {
		return this.codec().encode(input, ops, prefix);
	}

	@Override
	public String toString() {
		return "LazyCodec[" + this.codec() + "]";
	}

}

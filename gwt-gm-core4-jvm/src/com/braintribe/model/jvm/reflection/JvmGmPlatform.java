// ============================================================================
// Copyright BRAINTRIBE TECHNOLOGY GMBH, Austria, 2002-2022
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
// ============================================================================
package com.braintribe.model.jvm.reflection;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import com.braintribe.model.generic.ContextValue;
import com.braintribe.model.generic.GenericEntity;
import com.braintribe.model.generic.reflection.AbstractGmPlatform;
import com.braintribe.model.generic.reflection.EntityType;
import com.braintribe.model.generic.reflection.GenericModelTypeReflection;

public class JvmGmPlatform extends AbstractGmPlatform {

	@Override
	public GenericModelTypeReflection getTypeReflection() {
		return JvmGenericModelTypeReflection.getInstance();
	}

	@Override
	public void initialize() {
		// nothing to do
	}

	@Override
	public boolean isSingleThreaded() {
		return true;
	}

	@Override
	public String newUuid() {
		return UUID.randomUUID().toString();
	}

	@Override
	public <T> ContextValue<T> newContextValue() {
		return new ContextValue<T>() {
			private boolean bound;
			private T value;

			@Override public boolean isBound() { return bound; }
			@Override public T get() {
				if (!bound)
					throw new IllegalStateException("Context value is not bound");
				return value;
			}
			@Override public <R> R bind(T boundValue, Supplier<? extends R> action) {
				boolean previousBound = bound;
				T previousValue = value;
				bound = true;
				value = boundValue;
				try {
					return action.get();
				} finally {
					bound = previousBound;
					value = previousValue;
				}
			}
		};
	}

	@Override
	public <T extends GenericEntity> void registerStringifier(EntityType<T> baseType, Function<T, String> stringifier) {
		JvmStringifiers.register(baseType, stringifier);
	}

	@Override
	public String stringify(GenericEntity entity) {
		return JvmStringifiers.stringify(entity);
	}

}

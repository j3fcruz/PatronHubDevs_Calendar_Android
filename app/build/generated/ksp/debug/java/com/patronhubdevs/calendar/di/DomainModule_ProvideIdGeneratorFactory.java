package com.patronhubdevs.calendar.di;

import com.patronhubdevs.calendar.core.common.IdGenerator;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class DomainModule_ProvideIdGeneratorFactory implements Factory<IdGenerator> {
  @Override
  public IdGenerator get() {
    return provideIdGenerator();
  }

  public static DomainModule_ProvideIdGeneratorFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static IdGenerator provideIdGenerator() {
    return Preconditions.checkNotNullFromProvides(DomainModule.INSTANCE.provideIdGenerator());
  }

  private static final class InstanceHolder {
    static final DomainModule_ProvideIdGeneratorFactory INSTANCE = new DomainModule_ProvideIdGeneratorFactory();
  }
}

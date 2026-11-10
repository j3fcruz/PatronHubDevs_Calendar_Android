package com.patronhubdevs.calendar.widget;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class GlanceEventChangeNotifier_Factory implements Factory<GlanceEventChangeNotifier> {
  private final Provider<Context> contextProvider;

  public GlanceEventChangeNotifier_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public GlanceEventChangeNotifier get() {
    return newInstance(contextProvider.get());
  }

  public static GlanceEventChangeNotifier_Factory create(Provider<Context> contextProvider) {
    return new GlanceEventChangeNotifier_Factory(contextProvider);
  }

  public static GlanceEventChangeNotifier newInstance(Context context) {
    return new GlanceEventChangeNotifier(context);
  }
}

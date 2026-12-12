package com.mealmap.app.share;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class IngestRecipeWorker_AssistedFactory_Impl implements IngestRecipeWorker_AssistedFactory {
  private final IngestRecipeWorker_Factory delegateFactory;

  IngestRecipeWorker_AssistedFactory_Impl(IngestRecipeWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public IngestRecipeWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<IngestRecipeWorker_AssistedFactory> create(
      IngestRecipeWorker_Factory delegateFactory) {
    return InstanceFactory.create(new IngestRecipeWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<IngestRecipeWorker_AssistedFactory> createFactoryProvider(
      IngestRecipeWorker_Factory delegateFactory) {
    return InstanceFactory.create(new IngestRecipeWorker_AssistedFactory_Impl(delegateFactory));
  }
}

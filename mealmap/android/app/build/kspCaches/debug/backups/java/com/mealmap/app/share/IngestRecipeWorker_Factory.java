package com.mealmap.app.share;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.mealmap.app.data.repository.MealMapRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class IngestRecipeWorker_Factory {
  private final Provider<MealMapRepository> repositoryProvider;

  public IngestRecipeWorker_Factory(Provider<MealMapRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  public IngestRecipeWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, repositoryProvider.get());
  }

  public static IngestRecipeWorker_Factory create(Provider<MealMapRepository> repositoryProvider) {
    return new IngestRecipeWorker_Factory(repositoryProvider);
  }

  public static IngestRecipeWorker newInstance(Context appContext, WorkerParameters workerParams,
      MealMapRepository repository) {
    return new IngestRecipeWorker(appContext, workerParams, repository);
  }
}

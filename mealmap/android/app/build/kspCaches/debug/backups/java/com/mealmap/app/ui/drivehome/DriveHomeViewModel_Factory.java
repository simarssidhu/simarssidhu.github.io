package com.mealmap.app.ui.drivehome;

import com.mealmap.app.data.repository.MealMapRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DriveHomeViewModel_Factory implements Factory<DriveHomeViewModel> {
  private final Provider<MealMapRepository> repositoryProvider;

  public DriveHomeViewModel_Factory(Provider<MealMapRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public DriveHomeViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static DriveHomeViewModel_Factory create(Provider<MealMapRepository> repositoryProvider) {
    return new DriveHomeViewModel_Factory(repositoryProvider);
  }

  public static DriveHomeViewModel newInstance(MealMapRepository repository) {
    return new DriveHomeViewModel(repository);
  }
}

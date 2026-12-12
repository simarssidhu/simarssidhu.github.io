package com.mealmap.app.ui.schedule;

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
public final class ScheduleViewModel_Factory implements Factory<ScheduleViewModel> {
  private final Provider<MealMapRepository> repositoryProvider;

  public ScheduleViewModel_Factory(Provider<MealMapRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ScheduleViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ScheduleViewModel_Factory create(Provider<MealMapRepository> repositoryProvider) {
    return new ScheduleViewModel_Factory(repositoryProvider);
  }

  public static ScheduleViewModel newInstance(MealMapRepository repository) {
    return new ScheduleViewModel(repository);
  }
}

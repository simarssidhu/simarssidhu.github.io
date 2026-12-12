package com.mealmap.app.ui.recipes;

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
public final class RecipesViewModel_Factory implements Factory<RecipesViewModel> {
  private final Provider<MealMapRepository> repositoryProvider;

  public RecipesViewModel_Factory(Provider<MealMapRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RecipesViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RecipesViewModel_Factory create(Provider<MealMapRepository> repositoryProvider) {
    return new RecipesViewModel_Factory(repositoryProvider);
  }

  public static RecipesViewModel newInstance(MealMapRepository repository) {
    return new RecipesViewModel(repository);
  }
}

package com.mealmap.app.di;

import com.mealmap.app.data.local.MealMapDatabase;
import com.mealmap.app.data.local.RecipeDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideRecipeDaoFactory implements Factory<RecipeDao> {
  private final Provider<MealMapDatabase> dbProvider;

  public DatabaseModule_ProvideRecipeDaoFactory(Provider<MealMapDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public RecipeDao get() {
    return provideRecipeDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideRecipeDaoFactory create(
      Provider<MealMapDatabase> dbProvider) {
    return new DatabaseModule_ProvideRecipeDaoFactory(dbProvider);
  }

  public static RecipeDao provideRecipeDao(MealMapDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideRecipeDao(db));
  }
}

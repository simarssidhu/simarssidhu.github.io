package com.mealmap.app.di;

import com.mealmap.app.data.local.FridgeDao;
import com.mealmap.app.data.local.MealMapDatabase;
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
public final class DatabaseModule_ProvideFridgeDaoFactory implements Factory<FridgeDao> {
  private final Provider<MealMapDatabase> dbProvider;

  public DatabaseModule_ProvideFridgeDaoFactory(Provider<MealMapDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public FridgeDao get() {
    return provideFridgeDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideFridgeDaoFactory create(
      Provider<MealMapDatabase> dbProvider) {
    return new DatabaseModule_ProvideFridgeDaoFactory(dbProvider);
  }

  public static FridgeDao provideFridgeDao(MealMapDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideFridgeDao(db));
  }
}

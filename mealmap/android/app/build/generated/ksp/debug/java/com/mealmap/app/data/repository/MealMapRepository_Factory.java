package com.mealmap.app.data.repository;

import com.google.gson.Gson;
import com.mealmap.app.data.local.FridgeDao;
import com.mealmap.app.data.local.RecipeDao;
import com.mealmap.app.data.local.ScheduleDao;
import com.mealmap.app.data.remote.MealMapApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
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
public final class MealMapRepository_Factory implements Factory<MealMapRepository> {
  private final Provider<MealMapApi> apiProvider;

  private final Provider<FridgeDao> fridgeDaoProvider;

  private final Provider<RecipeDao> recipeDaoProvider;

  private final Provider<ScheduleDao> scheduleDaoProvider;

  private final Provider<Gson> gsonProvider;

  public MealMapRepository_Factory(Provider<MealMapApi> apiProvider,
      Provider<FridgeDao> fridgeDaoProvider, Provider<RecipeDao> recipeDaoProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<Gson> gsonProvider) {
    this.apiProvider = apiProvider;
    this.fridgeDaoProvider = fridgeDaoProvider;
    this.recipeDaoProvider = recipeDaoProvider;
    this.scheduleDaoProvider = scheduleDaoProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public MealMapRepository get() {
    return newInstance(apiProvider.get(), fridgeDaoProvider.get(), recipeDaoProvider.get(), scheduleDaoProvider.get(), gsonProvider.get());
  }

  public static MealMapRepository_Factory create(Provider<MealMapApi> apiProvider,
      Provider<FridgeDao> fridgeDaoProvider, Provider<RecipeDao> recipeDaoProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<Gson> gsonProvider) {
    return new MealMapRepository_Factory(apiProvider, fridgeDaoProvider, recipeDaoProvider, scheduleDaoProvider, gsonProvider);
  }

  public static MealMapRepository newInstance(MealMapApi api, FridgeDao fridgeDao,
      RecipeDao recipeDao, ScheduleDao scheduleDao, Gson gson) {
    return new MealMapRepository(api, fridgeDao, recipeDao, scheduleDao, gson);
  }
}

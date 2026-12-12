package com.mealmap.app.share;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = IngestRecipeWorker.class
)
public interface IngestRecipeWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.mealmap.app.share.IngestRecipeWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(
      IngestRecipeWorker_AssistedFactory factory);
}

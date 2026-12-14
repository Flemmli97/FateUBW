package io.github.flemmli97.fateubw.client.model;

import io.github.flemmli97.tenshilib.client.model.ModelPartsContainer;
import org.jetbrains.annotations.Nullable;

public interface TranslucentPartModel {

    @Nullable
    default ModelPartsContainer.ModelPartExtended[] translucentParts() {
        return null;
    }
}

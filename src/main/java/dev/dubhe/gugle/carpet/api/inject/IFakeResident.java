package dev.dubhe.gugle.carpet.api.inject;

import dev.dubhe.gugle.carpet.tools.player.FakePlayerResident;

import javax.annotation.Nullable;

public interface IFakeResident {
    @Nullable
    FakePlayerResident getGCAResident();

    default void saveGCAResidentOnShutdown() {
        FakePlayerResident resident = this.getGCAResident();
        if (resident != null) {
            resident.saveOnShutdown();
        }
    }
}

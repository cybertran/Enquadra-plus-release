package com.cybertran.enquadraplus.data.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateModelsTest {

    @Test
    fun protectedDatasetCannotApplyOrRollbackEvenWithPreviousVersion() {
        val state = DatasetUpdateState(
            dataset = UpdateDataset.CTB,
            status = UpdateStatus.PROTECTED,
            activeVersion = "v2",
            previousVersion = "v1",
            candidateVersion = "v3",
        )

        assertFalse(state.canApply)
        assertFalse(state.canRollback)
    }

    @Test
    fun validatedPreviousVersionRemainsRollbackEligibleWithoutIntegrityConflict() {
        val state = DatasetUpdateState(
            dataset = UpdateDataset.CTB,
            status = UpdateStatus.UP_TO_DATE,
            activeVersion = "v2",
            previousVersion = "v1",
        )

        assertTrue(state.canRollback)
    }
}

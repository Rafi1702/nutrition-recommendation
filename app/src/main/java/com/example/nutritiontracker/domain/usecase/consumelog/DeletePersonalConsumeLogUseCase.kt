package com.example.nutritiontracker.domain.usecase.consumelog

import javax.inject.Inject

class DeletePersonalConsumeLogUseCase @Inject constructor() {
    operator fun invoke(consumeIds: List<Int>): Result<Unit> {


        return Result.success(Unit)
    }

    operator fun invoke(consumeId: Int): Result<Unit> {
        return Result.success(Unit)
    }

}
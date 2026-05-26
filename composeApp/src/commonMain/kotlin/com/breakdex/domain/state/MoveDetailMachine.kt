package com.breakdex.domain.state

class MoveDetailMachine : Machine<MoveDetailState, MoveDetailEvent>(MoveDetailState.Idle) {

    override fun transition(state: MoveDetailState, event: MoveDetailEvent): MoveDetailState = when (state) {
        is MoveDetailState.Idle -> when (event) {
            is MoveDetailEvent.StartRename -> MoveDetailState.Renaming(
                currentName = event.currentName,
                newName = event.currentName
            )
            is MoveDetailEvent.RequestDelete -> MoveDetailState.ConfirmingDelete
            else -> state
        }
        is MoveDetailState.Renaming -> when (event) {
            is MoveDetailEvent.ConfirmRename -> MoveDetailState.SavingName(
                name = event.newName
            )
            is MoveDetailEvent.CancelRename -> MoveDetailState.Idle
            else -> state
        }
        is MoveDetailState.SavingName -> when (event) {
            is MoveDetailEvent.RenameComplete -> MoveDetailState.Idle
            else -> state
        }
        is MoveDetailState.ConfirmingDelete -> when (event) {
            is MoveDetailEvent.ConfirmDelete -> MoveDetailState.Deleting
            is MoveDetailEvent.CancelDelete -> MoveDetailState.Idle
            else -> state
        }
        is MoveDetailState.Deleting -> when (event) {
            is MoveDetailEvent.DeleteComplete -> MoveDetailState.Gone
            else -> state
        }
        is MoveDetailState.Gone -> state
    }
}

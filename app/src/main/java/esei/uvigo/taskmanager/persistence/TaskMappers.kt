package esei.uvigo.taskmanager.persistence

import esei.uvigo.taskmanager.api.TaskDto
import esei.uvigo.taskmanager.model.SyncState
import esei.uvigo.taskmanager.model.Task

/**
 * Convierte de Entidad (Base de Datos) a Modelo de Dominio (UI).
 */
fun TaskEntity.toDomain(): Task {
    return Task(
        id = this.localId,
        title = this.title,
        description = this.description,
        dueDate = this.dueDate,
        category = this.category,
        position = this.position,
        isDone = this.isDone
    )
}

/**
 * Convierte de DTO (Red) a Entidad (Base de Datos).
 * Se usa cuando descargamos datos del servidor para guardarlos en local.
 */
fun TaskDto.toEntity(): TaskEntity {
    return TaskEntity(
        localId = 0,
        remoteId = this.id,
        title = this.title,
        description = this.description,
        dueDate = this.dueDate,
        category = this.category,
        position = this.position,
        isDone = this.isDone,
        syncState = SyncState.SYNCED // Lo que viene del servidor ya está sincronizado
    )
}

/**
 * Convierte de Modelo de Dominio (UI) a Entidad (Base de Datos).
 * Se usa cuando creamos una tarea en la UI y queremos guardarla en Room.
 */
fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        localId = this.id ?: 0,
        remoteId = null,
        title = this.title,
        description = this.description,
        dueDate = this.dueDate,
        category = this.category,
        position = this.position,
        isDone = this.isDone,
        syncState = SyncState.SYNCED // Valor inicial, el repositorio lo cambiará a PENDING si es necesario
    )
}

/**
 * Convierte de Modelo de Dominio (UI) a DTO (Red).
 * Se usa para enviar datos al servidor.
 */
fun Task.toDto(): TaskDto {
    return TaskDto(
        id = null,
        title = this.title,
        description = this.description,
        dueDate = this.dueDate,
        category = this.category,
        position = this.position,
        isDone = this.isDone
    )
}
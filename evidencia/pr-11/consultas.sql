SELECT id, nombre, rol, activo FROM usuario ORDER BY id;
SELECT id, nombre, estado FROM recurso ORDER BY id;
SELECT id, usuario_id, recurso_id, motivo, estado FROM reserva ORDER BY id;
SELECT reserva_id, estado_anterior, estado_nuevo, usuario_responsable_id FROM historial_reserva ORDER BY id;
SELECT usuario_id, reserva_id, mensaje, estado_reserva FROM notificacion ORDER BY id;

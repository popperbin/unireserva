select current_database(), current_schema(), current_setting('server_version');
select extname from pg_extension where extname='btree_gist';
select tablename from pg_tables where schemaname=current_schema() order by 1;
select conname,pg_get_constraintdef(oid) from pg_constraint where connamespace=current_schema()::regnamespace and contype in ('f','x') order by 1;
select id,nombre,rol from usuario order by id;
select id,nombre,estado from recurso order by id;
select id,recurso_id,fecha_inicio,fecha_fin,estado,motivo from reserva order by id;
select reserva_id,estado_anterior,estado_nuevo,fecha_cambio,usuario_responsable_id from historial_reserva order by id;
select reserva_id,mensaje from notificacion order by id;

-- =====================================================================
--  MIGRACIÓN: dejar el catálogo solo con el Politécnico Colombiano Jaime Isaza Cadavid
--
--  Úsala UNA sola vez si ya habías ejecutado la versión anterior de supabase_schema.sql
--  (la que traía UNAL, UdeA, Univalle y UIS). En una base nueva no hace falta.
--
--  1. Ejecuta este archivo.
--  2. Ejecuta de nuevo database/supabase_schema.sql (es idempotente): carga el Politécnico,
--     sus 7 carreras de ingeniería con el pensum oficial, y reasigna los usuarios de prueba.
--
--  ⚠ Borra las demás universidades y, en cascada, sus carreras, materias y todo lo asociado
--    a esas materias (materiales, textos extraídos y materias de asesores/postulaciones).
--    Los usuarios NO se borran. Los archivos que ya estaban en Supabase Storage no se eliminan
--    del bucket; puedes borrarlos a mano desde Storage si quieres liberar espacio.
-- =====================================================================

begin;

delete from universidades
where sigla <> 'PCJIC';

commit;

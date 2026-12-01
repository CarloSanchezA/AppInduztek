-- Administrador inicial (mismas credenciales que la app Android).
-- Se inserta solo si todavia no existe un usuario "admin".
INSERT INTO usuarios (uuid, nombre, usuario, clave, rol, activo)
SELECT '00000000-0000-0000-0000-000000000001', 'Administrador', 'admin', 'Admin1234', 'Administrador', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE usuario = 'admin');


USE afinarte;
START TRANSACTION;
INSERT INTO propietario (codigo,nombre) VALUES ('PROP-001','Grupo Luna Ficticio'),('PROP-002','Músico Sol Ficticio');
INSERT INTO reparacion (codigo,descripcion,fecha_registro,propietario_codigo,estado,tipo,familia,piezas_reemplazadas,material,llaves_revisadas) VALUES
('MUS-0001','Cambio de piezas de guitarra',CURRENT_DATE,'PROP-001','REGISTRADO','CUERDA','GUITARRA',2,NULL,NULL),
('MUS-0002','Ajuste de cello',CURRENT_DATE,'PROP-001','REGISTRADO','CUERDA','CELLO',3,NULL,NULL),
('MUS-0003','Revisión de instrumento de madera',CURRENT_DATE,'PROP-002','REGISTRADO','VIENTO',NULL,NULL,'MADERA',4),
('MUS-0004','Revisión de instrumento de metal',CURRENT_DATE,'PROP-002','REGISTRADO','VIENTO',NULL,NULL,'METAL',6);
COMMIT;

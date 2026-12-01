/*INTEGRANTES:
Bencomo Moreno Mario Hector
Ochoa Aguilar Joel Enrique
Pereda Chaidez Daniel*/

-- CREACION BASE DE DATOS
create database ventas
go

use ventas
go


-- CREACION TABLAS

create table familias(
famid int not null,
famnombre varchar( 20) not null )
go

alter table familias add constraint pk_familias primary key ( famid)
go


create table articulos(
artid int not null,
artnombre varchar( 50 ) not null, 
artdescripcion varchar( 500) not null,
artprecio numeric( 12,2) not null,
artTamano char(1) not null,
famid int not null
)
go

alter table articulos add 
constraint pk_articulos primary key ( artid),
constraint fk_articulos_familias foreign key ( famid ) references familias(famid) ,
constraint cc_articulos_artTipo check( artTamano in( 'C','M','G'  ) ) 
go


-- ISERCION DE VALORES
insert familias values( 1, 'Abarrotes' ) 
insert familias values( 2, 'Verduras' ) 
insert familias values( 3, 'Lacteos' ) 
insert familias values( 4, 'Limpieza' ) 
go
insert articulos values( 1, 'Sal la fina', 'Sal de mar',12.34  , 'C', 1) 
insert articulos values( 2, 'Cajeta Coronado', 'Cajeta de cabra', 34.34 , 'C' , 1 ) 
insert articulos values( 3, 'Lim�n', 'Lim�n colima',3.45 ,'M', 2 ) 
insert articulos values( 4, 'Tomate', 'Tomate bola',21.12 , 'M', 2 ) 
insert articulos values( 5, 'Queso crema', 'Queso de vaca ligth', 43.45 , 'G', 3 ) 
insert articulos values( 6, 'Salchicha', 'Salchicha alemana',56.34  , 'G',  3) 
insert articulos values( 7, 'Trapeador', 'Trapeador rojo de madera',78.54 ,'G',4 ) 
insert articulos values( 8, 'Cloro', 'Cloro con aroma floral', 89.87, 'M', 4) 

select * from articulos


-- PROCEDIMIENTO ALMACENADO Sp_Mttoarticulos

create proc Sp_Mttoarticulos
@ArtID int output,
@ArtNombre varchar(50),
@ArtDescripcion varchar(500),
@ArtPrecio numeric(12,2),
@ArtTamano char(1),
@FamID int
as
begin
	declare @MSG varchar(500)

	begin try
		if exists( select * from articulos where artid = @ArtID )
		begin
			update articulos
			set artnombre = @ArtNombre,
				artdescripcion = @ArtDescripcion,
				artprecio = @ArtPrecio,
				artTamano = @ArtTamano,
				famid = @FamID
			where artid = @ArtID
		end
		else
		begin
			-- artid no es IDENTITY, por eso se busca la ultima clave mas uno
			select @ArtID = isnull( max( artid ), 0 ) + 1 from articulos

			-- se prende la bandera que revisa el trigger, se inserta y se apaga
			exec sp_set_session_context @key = N'PermiteInsertArticulo', @value = 1

			insert articulos( artid, artnombre, artdescripcion, artprecio, artTamano, famid )
			values( @ArtID, @ArtNombre, @ArtDescripcion, @ArtPrecio, @ArtTamano, @FamID )

			exec sp_set_session_context @key = N'PermiteInsertArticulo', @value = 0
		end
	end try
	begin catch
		-- si falla el insert la bandera no debe quedar prendida
		exec sp_set_session_context @key = N'PermiteInsertArticulo', @value = 0

		select @MSG = 'Error en Sp_Mttoarticulos: ' + error_message()
		raiserror( @MSG, 16, 10 )
	end catch
end
go

-- TRIGGER trgArticulosBloqueaInsercion

create trigger trgArticulosInsert
on articulos
after insert
as
begin
	if ( select permiteinsert from controlarticulos ) <> 1
	begin
		rollback transaction
		raiserror( 'No se permite insertar directo en articulos. Usa Sp_Mttoarticulos.', 16, 1 )
	end
end
go
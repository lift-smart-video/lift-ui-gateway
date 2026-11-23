
CREATE TABLE menu (
	id int8 NOT NULL,
	icon varchar(255) NULL,
	heading varchar(255) NULL,
	order_by int4 NULL,
	link varchar(255) NULL,
	display bool,
	active bool,
	CONSTRAINT menus_pkey PRIMARY KEY (id)
);

CREATE SEQUENCE menu_sequence
   START WITH 1
   INCREMENT BY 1
   NO MINVALUE
   NO MAXVALUE
   CACHE 1
   owned by menu.id ;


INSERT INTO public.menu (id , icon,heading,order_by,link,display,active)
	VALUES (nextval('menu_sequence'), 'icon icon-dashboard','Dashboard',1,'/liftui/dashboard',true,true);

INSERT INTO public.menu (id , icon,heading,order_by,link,display,active)
	VALUES (nextval('menu_sequence'), 'icon icon-camera-cctv','Devices',2,'/liftui/devices',true,false);

INSERT INTO public.menu (id , icon,heading,order_by,link,display,active)
	VALUES (nextval('menu_sequence'), 'icon icon-network','Networks',3,'/liftui/networks',true,false);


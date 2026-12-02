EATSILY
==========

Esqueleto de la asignatura Desarrollo Ágil de
Aplicaciones del Grado en Ingeniería Informática de la Escuela Superior de
Ingeniería Informática de la Universidad de Vigo.

## Dependencias
Este proyecto está diseñado para ser desarrollado en un entorno con:

* Maven 3
* Java 8
* MySQL 5.7.6+ o 8+

## Ejecución con Maven
La configuración de Maven ha sido preparada para permitir varios tipos de
ejecución.

### Ejecución de la aplicación con Tomcat y MySQL

El proyecto está configurado para poder ejecutar la aplicación sin tener que
realizar ninguna configuración adicional salvo tener disponible un servidor
MySQL en local.

La carpeta `db/init/` contiene, en ficheros numerados que se cargan en orden,
todas las consultas necesarias para crear la base de datos y el usuario
requeridos, con datos de ejemplo. Por lo tanto, podemos configurar
inicialmente la base de datos con el siguiente comando (desde la carpeta
`backend/`; **borra la base de datos `eatsily` si ya existe**):

`cat db/init/*.sql | mysql -u root -p`

Una vez configurada la base de datos podemos lanzar la ejecución con el comando:

`mvn -Prun -DskipTests=true package cargo:run`

mvn -Prun "-Dmaven.test.skip=true" package cargo:run

La aplicación se servirá en la URL local: http://localhost:9080/DAAExample

Para detener la ejecución podemos utilizar `Ctrl+C`.

### Ejecución de la aplicación con Tomcat y MySQL con redespliegue automático

Durante el desarrollo es interesante que la apliación se redespliegue de forma
automática cada vez que se hace un cambio. Para ello podemos utilizar el
siguiente comand:

`mvn -Prun -DskipTests=true package cargo:start fizzed-watcher:run`

La aplicación se servirá en la URL local: http://localhost:9080/DAAExample

Para detener la ejecución podemos utilizar `Ctrl+C`.

### Construcción con tests de unidad e integración

En esta construcción se ejecutarán todos los tests relacionados con el backend:

* **Unidad**: se utilizan para testear las entidades y las capas DAO y REST de
forma aislada.
* **Integración**: se utilizan para testear las capas REST y DAO de forma
integrada. Para este tipo de pruebas se utiliza una base de datos HSQL en
memoria.

El comando para lanzar esta construcción es:

`mvn install`

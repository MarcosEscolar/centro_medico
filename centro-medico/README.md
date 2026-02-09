# Sistema de Gestión de Centro Médico

## 📋 Descripción

Sistema de gestión de pacientes para un centro médico desarrollado con Spring Boot, JPA, Spring Security y Thymeleaf. Implementa control de acceso basado en roles (ADMIN, MEDICO, RECEPCION) con restricciones específicas según la matriz de permisos.

## 🎯 Características Principales

- ✅ Autenticación y autorización con Spring Security
- ✅ Gestión de usuarios con roles (ADMIN, MEDICO, RECEPCION)
- ✅ CRUD completo de pacientes con restricciones por rol
- ✅ Relaciones JPA entre entidades (Usuario ↔ Paciente)
- ✅ Interfaz web responsive con Bootstrap 5
- ✅ Persistencia con MySQL y Hibernate
- ✅ Contraseñas cifradas con BCrypt

## 🏗️ Arquitectura del Proyecto

```
centro-medico/
├── src/
│   └── main/
│       ├── java/es/campusfp/webapp/
│       │   ├── controller/
│       │   │   ├── HomeController.java
│       │   │   └── PacienteController.java
│       │   ├── model/
│       │   │   ├── Usuario.java
│       │   │   ├── Paciente.java
│       │   │   └── RolUsuario.java
│       │   ├── repository/
│       │   │   ├── UsuarioRepository.java
│       │   │   └── PacienteRepository.java
│       │   ├── service/
│       │   │   ├── CustomUserDetailsService.java
│       │   │   ├── SecurityConfig.java
│       │   │   ├── UsuarioService.java
│       │   │   └── PacienteService.java
│       │   └── WebApplication.java
│       └── resources/
│           ├── static/css/
│           │   └── style.css
│           ├── templates/
│           │   ├── layout/
│           │   │   └── base.html
│           │   ├── productos/
│           │   │   ├── lista.html
│           │   │   ├── detalle.html
│           │   │   └── formulario.html
│           │   ├── login.html
│           │   ├── dashboard.html
│           │   └── acceso-denegado.html
│           └── application.properties
├── database.sql
├── pom.xml
└── README.md
```

## 🔧 Requisitos Previos

- **Java**: JDK 17 o superior
- **Maven**: 3.8+
- **MySQL**: 8.0+
- **IDE**: IntelliJ IDEA, Eclipse o VS Code

## 📦 Instalación y Configuración

### 1. Clonar o Crear el Proyecto

```bash
# Si está en un repositorio
git clone <url-repositorio>
cd centro-medico

# Si es un proyecto nuevo, copie todos los archivos al directorio
```

### 2. Configurar la Base de Datos

#### Opción A: Crear la base de datos manualmente

```bash
# Conectar a MySQL
mysql -u root -p

# Ejecutar el script
source database.sql
# o
mysql -u root -p < database.sql
```

#### Opción B: Desde MySQL Workbench

1. Abrir MySQL Workbench
2. Conectar al servidor
3. File → Open SQL Script → Seleccionar `database.sql`
4. Ejecutar el script completo

### 3. Verificar Credenciales de Base de Datos

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/centro_medico
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD_AQUI
```

### 4. Compilar el Proyecto

```bash
# Con Maven
mvn clean install

# Si usa Maven Wrapper
./mvnw clean install
```

### 5. Ejecutar la Aplicación

```bash
# Opción 1: Con Maven
mvn spring-boot:run

# Opción 2: Con Maven Wrapper
./mvnw spring-boot:run

# Opción 3: Ejecutar JAR compilado
java -jar target/centro-medico-1.0.0.jar
```

### 6. Acceder a la Aplicación

Abrir navegador en: `http://localhost:8080`

## 👥 Usuarios de Prueba

| Usuario | Contraseña | Rol | Permisos |
|---------|------------|-----|----------|
| `admin` | `password123` | ADMIN | Acceso total al sistema |
| `dr.garcia` | `password123` | MEDICO | Gestiona sus propios pacientes |
| `dra.martinez` | `password123` | MEDICO | Gestiona sus propios pacientes |
| `recepcion` | `password123` | RECEPCION | Solo lectura de pacientes |

## 🔐 Matriz de Permisos

| Acción | ADMIN | MEDICO | RECEPCION |
|--------|:-----:|:------:|:---------:|
| Login/Logout | ✅ | ✅ | ✅ |
| Ver todos los pacientes | ✅ | ❌ | ✅ |
| Ver solo sus pacientes | ✅ | ✅ | ❌ |
| Crear paciente | ✅ | ✅ | ❌ |
| Editar paciente | ✅ | ✅ (solo suyos) | ❌ |
| Eliminar paciente | ✅ | ❌ | ❌ |
| Gestionar usuarios | ✅ | ❌ | ❌ |

## 🧪 Pruebas de Funcionalidad

### Test 1: Login como ADMIN
1. Acceder a `http://localhost:8080/login`
2. Usuario: `admin`, Contraseña: `password123`
3. Verificar dashboard con acceso total
4. Crear, editar y eliminar pacientes

### Test 2: Login como MEDICO
1. Usuario: `dr.garcia`, Contraseña: `password123`
2. Verificar que solo ve sus pacientes (2 pacientes)
3. Intentar editar un paciente de otro médico → Debe denegar
4. Crear un nuevo paciente → Se asigna automáticamente

### Test 3: Login como RECEPCION
1. Usuario: `recepcion`, Contraseña: `password123`
2. Verificar que ve todos los pacientes (4)
3. Intentar crear paciente → Botón no visible
4. Intentar editar → Botón no visible

### Test 4: Acceso No Autorizado
1. Login como MEDICO
2. Intentar acceder a `/usuarios` → Error 403
3. Verificar redirección a página "Acceso Denegado"

## 📊 Estructura de la Base de Datos

### Tabla `usuarios`
```sql
- id (BIGINT, PK, AUTO_INCREMENT)
- username (VARCHAR(50), UNIQUE)
- email (VARCHAR(100), UNIQUE)
- password_hash (VARCHAR(255))
- nombre (VARCHAR(100))
- rol (ENUM: 'ADMIN', 'MEDICO', 'RECEPCION')
- activo (BOOLEAN)
- fecha_creacion (TIMESTAMP)
```

### Tabla `pacientes`
```sql
- id (BIGINT, PK, AUTO_INCREMENT)
- nombre (VARCHAR(100))
- apellidos (VARCHAR(100))
- dni (VARCHAR(15), UNIQUE)
- telefono (VARCHAR(20))
- fecha_nacimiento (DATE)
- historial (TEXT)
- medico_id (BIGINT, FK → usuarios.id)
- activo (BOOLEAN)
- fecha_creacion (TIMESTAMP)
```

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Spring Boot | 3.2.0 | Framework principal |
| Spring Data JPA | 3.2.0 | Persistencia ORM |
| Spring Security | 6.2.0 | Autenticación y autorización |
| Hibernate | 6.4.0 | Implementación JPA |
| MySQL Connector | 8.2.0 | Driver JDBC |
| Thymeleaf | 3.1.2 | Motor de plantillas |
| Bootstrap | 5.3.0 | Framework CSS |
| Lombok | 1.18.30 | Reducción de código boilerplate |

## 📝 Notas Importantes

### Contraseñas
- Todas las contraseñas están cifradas con BCrypt (10 rounds)
- Hash de ejemplo para `password123`: `$2a$10$rO9Y4WmXGzrSRPbRBfNziu5YvhQGkGvG8zqHjJGQDPCCPPCPPCPPu`

### Logs
- Los logs de SQL están activados en modo DEBUG
- Ver en consola todas las queries ejecutadas

### Seguridad
- CSRF habilitado por defecto
- Sesiones gestionadas por Spring Security
- Passwords nunca en texto plano

## 🐛 Solución de Problemas

### Error: "Access denied for user"
**Solución**: Verificar credenciales MySQL en `application.properties`

### Error: "Table doesn't exist"
**Solución**: Ejecutar el script `database.sql` completo

### Error: "Port 8080 already in use"
**Solución**: Cambiar puerto en `application.properties`:
```properties
server.port=8081
```

### Error: "Bean creation exception"
**Solución**: Verificar que todas las dependencias en `pom.xml` estén correctas

### La aplicación no arranca
**Solución**: 
1. Verificar Java 17+: `java -version`
2. Limpiar proyecto: `mvn clean`
3. Recompilar: `mvn install`

## 📸 Capturas de Pantalla Esperadas

Para la entrega, incluir:
1. **Login exitoso** con cada rol
2. **Dashboard** según rol (ADMIN, MEDICO, RECEPCION)
3. **Lista de pacientes** filtrada por rol
4. **Crear paciente** (ADMIN/MEDICO)
5. **Editar paciente** con restricciones
6. **Acceso denegado** (403) al intentar acción no permitida

## 👨‍💻 Autor

**Campus FP - Módulo de Acceso a Datos**

## 📄 Licencia

Este proyecto es material educativo para la actividad evaluable RA3.

## ✅ Checklist de Entrega

- [ ] Base de datos creada y poblada
- [ ] Proyecto compila sin errores
- [ ] Aplicación arranca correctamente
- [ ] Login funciona con todos los roles
- [ ] Restricciones de acceso funcionan
- [ ] CRUD de pacientes operativo
- [ ] Relaciones JPA funcionando (Foreign Key)
- [ ] Script SQL incluido
- [ ] Capturas de pantalla realizadas
- [ ] Código comentado y limpio

---

**¡Buena suerte con el examen! 🚀**

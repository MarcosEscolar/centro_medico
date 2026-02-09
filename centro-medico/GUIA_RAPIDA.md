# 🚀 GUÍA RÁPIDA - Centro Médico

## ⏱️ Pasos Rápidos (15 minutos)

### 1️⃣ CREAR LA BASE DE DATOS (2 minutos)

```bash
# Abrir MySQL
mysql -u root -p

# Ejecutar
source database.sql
```

**O desde MySQL Workbench:**
- Abrir → `database.sql` → Ejecutar todo

### 2️⃣ CONFIGURAR APLICACIÓN (1 minuto)

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.password=TU_PASSWORD_MYSQL
```

### 3️⃣ COMPILAR Y EJECUTAR (2 minutos)

```bash
# Compilar
mvn clean install

# Ejecutar
mvn spring-boot:run
```

### 4️⃣ PROBAR LA APLICACIÓN (10 minutos)

**Abrir:** `http://localhost:8080`

**Usuarios de prueba:**
- **ADMIN:** `admin` / `password123`
- **MÉDICO:** `dr.garcia` / `password123`
- **RECEPCIÓN:** `recepcion` / `password123`

---

## 📋 Checklist Obligatorio para Aprobar

### ✅ Bloque 1: Base de Datos (2 puntos)
- [ ] Base de datos `centro_medico` creada
- [ ] Tabla `usuarios` con ENUM de roles
- [ ] Tabla `pacientes` con FK a usuarios
- [ ] 4 usuarios insertados (1 ADMIN, 2 MEDICO, 1 RECEPCION)
- [ ] 4 pacientes insertados
- [ ] `application.properties` configurado correctamente

### ✅ Bloque 2: Entidades JPA (2 puntos)
- [ ] Clase `Usuario` con anotaciones JPA
- [ ] Clase `Paciente` con anotaciones JPA
- [ ] ENUM `RolUsuario` creado
- [ ] Relación `@ManyToOne` en Paciente → Usuario
- [ ] Relación `@OneToMany` en Usuario → List<Paciente>
- [ ] `@JoinColumn` configurado

### ✅ Bloque 3: Repositorios (1 punto)
- [ ] `UsuarioRepository` extiende `JpaRepository`
- [ ] Método `findByUsername` implementado
- [ ] `PacienteRepository` extiende `JpaRepository`
- [ ] Método `findByMedicoId` implementado

### ✅ Bloque 4: Spring Security (2.5 puntos)
- [ ] `CustomUserDetailsService` implementado
- [ ] `SecurityConfig` con `SecurityFilterChain`
- [ ] Rutas protegidas por rol
- [ ] Formulario de login funciona
- [ ] Logout funciona
- [ ] Página de acceso denegado

**TOTAL OBLIGATORIO: 7.5 puntos**

---

## 🧪 Pruebas Mínimas Requeridas

### Test 1: ADMIN
```
Login → admin / password123
✓ Ve todos los pacientes (4)
✓ Puede crear paciente
✓ Puede editar cualquier paciente
✓ Puede eliminar paciente
```

### Test 2: MEDICO
```
Login → dr.garcia / password123
✓ Ve solo sus pacientes (2)
✓ Puede crear paciente
✓ Puede editar sus pacientes
✗ NO puede editar pacientes de otros
✗ NO puede eliminar
```

### Test 3: RECEPCION
```
Login → recepcion / password123
✓ Ve todos los pacientes (4)
✗ NO puede crear
✗ NO puede editar
✗ NO puede eliminar
```

### Test 4: Acceso Denegado
```
Login como MEDICO → dr.garcia
Intentar acceder a /usuarios
✓ Muestra error 403
✓ Redirige a página "Acceso Denegado"
```

---

## 🎯 Capturas de Pantalla Necesarias

1. **Login exitoso** - Pantalla de login con credenciales
2. **Dashboard ADMIN** - Mostrando permisos totales
3. **Dashboard MEDICO** - Mostrando solo sus pacientes
4. **Dashboard RECEPCION** - Mostrando modo lectura
5. **Lista de pacientes** - Filtrada según rol
6. **Crear/Editar paciente** - Formulario funcionando
7. **Error 403** - Acceso denegado en acción

---

## 🆘 Problemas Comunes y Soluciones

| Problema | Solución Rápida |
|----------|----------------|
| No conecta a MySQL | Verificar password en `application.properties` |
| Tabla no existe | Ejecutar `database.sql` completo |
| Puerto 8080 ocupado | Cambiar a `server.port=8081` |
| Error de compilación | `mvn clean install` |
| No arranca la app | Verificar Java 17+: `java -version` |

---

## 📁 Archivos Clave

```
✅ database.sql ..................... Script de base de datos
✅ pom.xml .......................... Dependencias Maven
✅ application.properties ........... Configuración
✅ Usuario.java ..................... Entidad con @OneToMany
✅ Paciente.java .................... Entidad con @ManyToOne
✅ UsuarioRepository.java ........... JPA Repository
✅ PacienteRepository.java .......... JPA Repository
✅ CustomUserDetailsService.java .... Spring Security
✅ SecurityConfig.java .............. Configuración seguridad
✅ HomeController.java .............. Login/Dashboard
✅ PacienteController.java .......... CRUD Pacientes
```

---

## ⚠️ IMPORTANTE

### Para APROBAR (mínimo 5.0):
- ✅ Completar **LOS 4 PRIMEROS BLOQUES** (7.5 puntos)
- ✅ Aplicación **FUNCIONANDO** al acabar el tiempo
- ✅ **ENTREGADA** dentro del plazo

### Si NO se cumple:
- ❌ Nota máxima: **4.0 (SUSPENSO)**
- ❌ Aunque esté "casi terminada"

---

## 🏁 Antes de Entregar

- [ ] Proyecto compila: `mvn clean install`
- [ ] Aplicación arranca: `mvn spring-boot:run`
- [ ] Login funciona con los 3 roles
- [ ] Restricciones de acceso operativas
- [ ] Capturas de pantalla realizadas
- [ ] Base de datos poblada

---

**¡Éxito en el examen! 💪**

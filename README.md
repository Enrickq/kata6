# Kata 6 · Persistencia con SQLite

Una consulta lista las personas a partir de un identificador mínimo, en orden de identificador, y muestra el número de resultados. La misma consulta se puede ejecutar sobre SQLite o sobre una colección en memoria.

**Vídeo** · [Ver la defensa de la Kata 6 en YouTube](https://youtu.be/E0vjXtFWaNs)

## Compilar y ejecutar

Usa un JDK 26 y Maven 3.9.x. La primera compilación descarga el controlador Xerial SQLite JDBC 3.54.1.0 y JUnit Jupiter 5.12.2. Maven copia las dependencias de ejecución a `target/lib/`. Ejecuta desde la raíz del proyecto.

```powershell
mvn clean package
java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar init
java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar sqlite 2
java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar memoria 2
```

`init` prepara `people.db` con los recursos `src/main/resources/db/schema.sql` y `people.sql`. Conserva las filas que ya existen. Con una base recién inicializada, ambos adaptadores dan este resultado:

```text
2 | Bruno | 2001-01-01
3 | Carla | 1970-01-01
Total: 2
```

Puedes omitir el mínimo para leer desde el id 1. Para usar otro archivo, ejecuta `init ensayo.db` y después `sqlite 2 ensayo.db` como argumentos del mismo JAR. `memoria 99` y `sqlite 99` producen `Total: 0` con los datos iniciales.

## Diseño

| Clase o recurso | Responsabilidad |
| --- | --- |
| `architecture.Person` | Representa el identificador, nombre y fecha de nacimiento. |
| `architecture.PersonStore` | Define el puerto de salida. `fromId` incluye el límite y devuelve los resultados ordenados. |
| `architecture.PeopleReport` | Recibe el puerto y presenta personas y total. Expresa las fechas en UTC. |
| `infrastructure.SqlitePersonRepository` | Abre la base en modo de lectura, enlaza el mínimo en un `PreparedStatement` y transforma cada fila en un `Person`. |
| `infrastructure.InMemoryPersonRepository` | Implementa el mismo contrato aplicando el filtro y el orden a una lista. |
| `infrastructure.DatabaseSetup` | Ejecuta el esquema y los datos de ejemplo dentro de una transacción. |
| `Main` | Selecciona la implementación según el argumento y presenta los fallos al usuario. |

El adaptador lee `birthday` como segundos desde el comienzo de la época Unix y lo convierte con `Instant.ofEpochSecond`. La conexión, la sentencia y el cursor se cierran con `try-with-resources`. Un fallo de lectura se comunica mediante `PersonStoreException`, que conserva la `SQLException` original. La consola devuelve código 1 ante un fallo de persistencia y 2 ante argumentos inválidos.

## Repeticiones

Las tres variantes verificadas están en `repeticion-1`, `repeticion-2` y `repeticion-3`. La primera usa los tres registros iniciales. La segunda cambia el nombre de la tercera persona en los dos orígenes. La tercera vuelve a los datos iniciales y comprueba el límite superior del filtro. Cada rama parte de la misma base y trabaja el puerto, la conexión, la consulta, el mapeo y el uso desde `Main`. La versión evaluable se publica en `main`.

## Verificación reproducible

`mvn test` ejecuta las pruebas con bases temporales. Las pruebas comprueban las fechas, el orden, la igualdad de los dos resúmenes, el mínimo inclusivo, los resultados vacíos, la reinicialización y la respuesta a una tabla o una base ausentes. También comprueban la salida de consola y los códigos de error. Maven deja el informe en `target/surefire-reports/`.

Para reproducir el fallo de conexión en PowerShell, usa una base de ensayo nueva. El ejemplo reserva un nombre propio, retira el archivo durante la lectura y lo restaura al terminar.

```powershell
$db = "ensayo-$([guid]::NewGuid().ToString('N')).db"
java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar init $db
Move-Item -LiteralPath $db -Destination "$db.apartada"
try {
    java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar sqlite 1 $db
    $LASTEXITCODE       # 1
    Test-Path -LiteralPath $db    # False
} finally {
    Move-Item -LiteralPath "$db.apartada" -Destination $db
}
java --enable-native-access=ALL-UNNAMED -jar target/kata6.jar sqlite 2 $db
```

El mensaje de fallo identifica la base que no se pudo leer. Tras restaurarla, la consulta vuelve a mostrar dos personas. El modo SQLite `ro` impide que una lectura de un archivo ausente cree una base vacía.

## Resultado de las tres sesiones

En cada sesión se compiló y se comprobó su variante. SQLite y memoria devolvieron dos personas para el mínimo 2. La consulta con mínimo 99 devolvió cero filas. Con la base apartada, la lectura devolvió el código 1. La tercera variante incluye la prueba del mayor entero.

# Procesamiento de ventas con Spark

Proyecto Maven multi-módulo (Java 17, Spark y Spring Boot). `contracts` define contratos compartidos; `spark/spark-core` contiene el flujo medallón, calidad, publicación y seguimiento; `spark/spark-plantilla` adapta la extracción y validación al CSV de ventas; `backend-api` es la interfaz API. El CSV de entrada está en `data/Dataset_clase.csv`.

## Ejecución

Desde la raíz del repositorio, compila con `./mvnw -pl spark/spark-plantilla -am package`. El ejecutable configurado por Maven usa `pe.edu.vallegrande.job.plantilla.PlantillaJob`. Al ejecutarlo, pasa opcionalmente: `<directorio-entrada> <directorio-salida> <ratio-rechazo> <segundos-ui>`. Sin argumentos usa `data`, `runtime/plantilla` y ratio `0.05`. Las rutas relativas se resuelven desde el directorio actual; la carpeta de salida se crea automáticamente.

Los artefactos, reportes y archivos temporales de ejecución quedan bajo `runtime/plantilla`; no se escriben junto al CSV. Cambia el primer argumento para apuntar a otro directorio de entrada y el segundo para elegir otra salida. El extractor espera un CSV llamado `Dataset_clase.csv` con las columnas declaradas en `PlantillaSchema`.

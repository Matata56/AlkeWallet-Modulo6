# Alke Wallet — Proyecto Módulo 6

Billetera digital Android desarrollada en Kotlin con arquitectura **MVVM + Repository**, que consume una API REST externa con Retrofit, persiste datos localmente con Room y carga imágenes con Picasso.

## Funcionalidades

- Registro e inicio de sesión con validación de campos
- Saldo personal por usuario (parte en $0, se carga con depósitos)
- Depósitos a la cuenta propia
- Transferencias entre usuarios con validación de saldo y operación atómica
- Historial unificado de movimientos (depósitos, enviados, recibidos) con código de colores
- Edición de foto de perfil mediante URL (cargada con Picasso)
- Acceso sin conexión a datos previamente cargados
- Precarga automática de 10 usuarios demo desde la API REST al primer arranque

## Arquitectura

```
app/src/main/java/com/alkewallet/
├── model/              # Entidades: User, Transaction
├── data/
│   ├── local/          # Room: AppDatabase, UserDao, TransactionDao
│   ├── remote/         # Retrofit: ApiService, RetrofitClient
│   └── repository/     # WalletRepository (única fuente de verdad)
├── viewmodel/          # AuthViewModel, TransactionViewModel
├── ui/
│   ├── login/          # LoginActivity
│   ├── register/       # RegisterActivity
│   ├── home/           # HomeActivity + TransactionAdapter
│   ├── transaction/    # NewTransactionActivity (transferencias)
│   └── profile/        # EditProfileActivity (foto de perfil)
└── util/Result.kt      # Sealed class para Success/Error/Loading
```

### Flujo de datos

La comunicación sigue el patrón MVVM con una capa Repository intermedia:

**View** (Activity) observa LiveData del **ViewModel**, que llama al **Repository**, y este decide si obtener los datos desde **Retrofit** (API externa) o **Room** (base de datos local). Los datos vuelven por LiveData y la vista se actualiza automáticamente.

### Decisiones de diseño

- **Patrón Repository**: se implementó una capa Repository entre el ViewModel y las fuentes de datos (Retrofit y Room). Esto permite que el ViewModel sea agnóstico respecto al origen de los datos, facilita las pruebas unitarias y centraliza la lógica de acceso a datos.
- **Sealed class Result**: se creó `Result<T>` con tres estados (Success, Error, Loading) para envolver los resultados de operaciones asíncronas. Esto permite que la UI maneje los estados de forma segura con `when`, y el compilador obliga a cubrir todos los casos.
- **Transacciones atómicas con Room**: las transferencias entre usuarios usan `db.withTransaction { }` para garantizar que las operaciones de débito, crédito e inserción se ejecuten todas o ninguna, evitando inconsistencias en los saldos.
- **Desnormalización de emails en Transaction**: se guardan `senderEmail` y `receiverEmail` directamente en la entidad Transaction para evitar JOINs al renderizar el historial y preservar el valor histórico incluso si un usuario cambia su email.

## Principales clases y responsabilidades

| Clase | Capa MVVM | Responsabilidad |
|---|---|---|
| `User.kt` | Model | Entidad Room que representa al usuario con saldo y avatar |
| `Transaction.kt` | Model | Entidad Room que representa una transferencia entre usuarios |
| `UserDao.kt` | Model | Interfaz DAO con operaciones CRUD sobre usuarios |
| `TransactionDao.kt` | Model | Interfaz DAO para insertar y consultar transacciones |
| `AppDatabase.kt` | Model | Singleton de Room que expone los DAOs |
| `ApiService.kt` | Model | Interfaz Retrofit con endpoints GET y POST |
| `RetrofitClient.kt` | Model | Singleton que construye la instancia de Retrofit |
| `WalletRepository.kt` | Model | Coordina Retrofit y Room; contiene lógica de negocio |
| `AuthViewModel.kt` | ViewModel | Gestiona login y registro con validación de campos |
| `TransactionViewModel.kt` | ViewModel | Gestiona transferencias, depósitos, destinatarios y avatar |
| `LoginActivity.kt` | View | Pantalla de inicio de sesión |
| `RegisterActivity.kt` | View | Pantalla de registro con validaciones |
| `HomeActivity.kt` | View | Pantalla principal con saldo, historial y botones |
| `NewTransactionActivity.kt` | View | Pantalla de transferencia con Spinner de destinatarios |
| `EditProfileActivity.kt` | View | Pantalla de edición de foto de perfil |
| `TransactionAdapter.kt` | View | RecyclerView adapter con colores por tipo de movimiento |

## Base de datos local (Room)

Room gestiona dos tablas: `users` (con campos id, name, email, password, balance, avatarUrl) y `transactions` (con campos id, senderId, receiverId, senderEmail, receiverEmail, amount, description, date). Los DAOs exponen tanto funciones `suspend` para operaciones puntuales como `LiveData` para observación reactiva desde la UI.

## Comunicación con API REST (Retrofit)

Se utiliza `https://jsonplaceholder.typicode.com/` como API pública de prueba. Al primer arranque, se hace un GET a `/users` para precargar 10 usuarios demo en Room. Las transferencias hacen un POST simulado a `/posts`. RetrofitClient se implementa como singleton con `GsonConverterFactory` para serialización JSON.

## Manejo de errores

Los errores se gestionan en el Repository con bloques try/catch que distinguen `IOException` (problemas de red) de excepciones generales. Todos los resultados se envuelven en `sealed class Result` con mensajes legibles para el usuario. Las validaciones de datos (email válido, password mínimo 6 caracteres, saldo suficiente) se realizan antes de ejecutar la operación.

## Tecnologías

- Kotlin 1.9.22 + Coroutines
- Android Gradle Plugin 8.2
- Retrofit 2.9 + Gson
- Room 2.6.1
- Picasso 2.8
- Lifecycle ViewModel + LiveData
- JUnit 4 + Mockito (tests unitarios)

## Ejecutar tests

- Unitarios: `./gradlew test`
- Instrumentados (Room): `./gradlew connectedAndroidTest`

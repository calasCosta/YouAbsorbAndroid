# Module 1 architecture

```text
:app                        MainActivity, UI screens, navigation, ViewModel, composition root
  ├── :core:domain          Plain Kotlin models, safe-area geometry, repository interfaces
  ├── :core:data            DemoContent + InMemoryLearningRepository implementing the port
  ├── :core:designsystem    Shared Compose brand theme, components, previews
  └── :core:network         Explicit unavailable backend gateway; no live endpoints

:core:data ────────────────> :core:domain
:core:designsystem ────────> :core:domain
```

The app imports interfaces from domain, binds the `InMemoryLearningRepository` in `AppContainer`, and hands that interface to `YouAbsorbViewModel` through `YouAbsorbViewModelFactory`. No screen imports Firebase or HTTP clients. Chat uses a clearly labeled demo answer, not an actual AI endpoint.

## Architectural choices

- **Manual DI instead of Hilt:** Module 1 intentionally avoids the additional annotation processor configuration; the composition root can migrate to Hilt when multiple real service implementations exist.
- **Compose snapshot state:** The original demo screens require synchronous in-memory state. Module 2+ should evolve repositories to `Flow` and ViewModels to immutable `UiState` as network/persistence becomes real.
- **App navigation:** Small route stack with root-tab replacement. More advanced Navigation Compose deep links and state restoration are deferred.
- **Networking:** `BackendGateway` is a typed boundary returning `Unavailable` until a real authenticated service is configured. It does not pretend that a backend exists.
- **Player protection:** `SafeAreaPolicy.belowPlayer` fails closed if bounds are unverified. It is pure geometry only; actual Android/YouTube bounds detection belongs to the high-risk integration module.
- **Sample data:** `core:data` currently provides ephemeral sample words and captions. No app or user data is uploaded or stored persistently.

## Module boundaries

- `:core:domain` must not depend on Android or Compose.
- `:core:data` may depend on `:core:domain`, never `:app`.
- `:core:designsystem` owns UI primitives, not business rules.
- `:app` composes navigation and presentation state; future feature modules can replace app packages gradually.

## Development after Module 1

Module 2 will investigate Android assistant-role invocation and exact YouTube video context. Module 3 validates transcript acquisition. Module 4 validates real player-safe positioning. None is implemented by the current source foundation.

# Taxist

## О проекте

Taxist - это Android-приложение чатбота с ИИ, которое работает как стандартный ассистент с возможностью захвата скриншотов. Проект следует принципам чистой архитектуры с многоуровневой структурой модулей.

Скриншоты в директории [images](./images)

## Модули с юнит-тестами

Юнит-тесты написаны для следующих модулей и use cases:

- `core/domain`
  - [SendStreamingMessageUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/message/SendStreamingMessageUseCaseTest.kt) - отправка потоковых сообщений
  - [SendMessageUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/message/SendMessageUseCaseTest.kt) - отправка обычных сообщений
  - [GetMessagesUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/message/GetMessagesUseCaseTest.kt) - получение сообщений
  - [ListMcpServersUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/mcp/ListMcpServersUseCaseTest.kt) - получение списка MCP-серверов
  - [AddMcpServerUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/mcp/AddMcpServerUseCaseTest.kt) - добавление MCP-сервера
  - [UpdateMcpServerUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/mcp/UpdateMcpServerUseCaseTest.kt) - обновление MCP-сервера
  - [DeleteMcpServerUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/mcp/DeleteMcpServerUseCaseTest.kt) - удаление MCP-сервера
  - [ToggleMcpServerUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/mcp/ToggleMcpServerUseCaseTest.kt) - переключение состояния MCP-сервера
  - [GetToolPreferencesUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/tools/GetToolPreferencesUseCaseTest.kt) - получение настроек инструментов
  - [UpdateToolPreferenceUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/tools/UpdateToolPreferenceUseCaseTest.kt) - обновление настроек инструментов
  - [GetProvidersUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/provider/GetProvidersUseCaseTest.kt) - получение списка провайдеров
  - [SetActiveProviderUseCase](core/domain/src/test/kotlin/ru/renattele/taxist/core/domain/usecase/provider/SetActiveProviderUseCaseTest.kt) - установка активного провайдера

- `feature/settings/impl`
  - [GetServerConnectionStatusUseCase](feature/settings/impl/src/test/kotlin/ru/renattele/taxist/feature/settings/GetServerConnectionStatusUseCaseTest.kt) - получение статуса подключения к серверу
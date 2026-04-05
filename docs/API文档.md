# 应用系统守护管理系统API文档

## 1. 概述

本文档描述了应用系统守护管理系统的API接口设计，包括服务器管理、应用管理、服务守护和日志管理等模块的接口定义。

### 1.1 基础URL

所有API接口的基础URL为：`http://localhost:8080`

### 1.2 响应格式

所有API接口的响应格式为JSON，包含以下字段：

- `success`：布尔值，表示操作是否成功
- `message`：字符串，操作结果描述
- `data`：对象或数组，返回的数据

## 2. 服务器管理API

### 2.1 获取服务器列表

**接口路径**：`/server/list`

**请求方法**：GET

**功能描述**：获取所有服务器的列表

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取服务器列表成功",
  "data": [
    {
      "id": 1,
      "name": "服务器1",
      "ip": "192.168.1.1",
      "port": 22,
      "username": "admin",
      "osType": "Linux",
      "osVersion": "Ubuntu 20.04",
      "department": "技术部",
      "cpuUsage": 50.5,
      "memoryUsage": 60.2,
      "diskUsage": 70.3,
      "usedMemory": 4096,
      "usedDisk": 102400,
      "lastCheckTime": "2023-10-01 12:00:00",
      "createTime": "2023-09-01 00:00:00",
      "updateTime": "2023-09-15 00:00:00"
    }
  ]
}
```

### 2.2 添加服务器

**接口路径**：`/server/add`

**请求方法**：POST

**功能描述**：添加新的服务器

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| name | String | 是 | 服务器名称 |
| ip | String | 是 | IP地址 |
| port | Integer | 是 | 端口号 |
| username | String | 是 | 登录用户名 |
| password | String | 是 | 登录密码 |
| osType | String | 是 | 操作系统类型 |
| osVersion | String | 是 | 操作系统版本 |
| department | String | 是 | 所属部门 |

**响应数据**：

```json
{
  "success": true,
  "message": "添加服务器成功",
  "data": {
    "id": 1,
    "name": "服务器1",
    "ip": "192.168.1.1",
    "port": 22,
    "username": "admin",
    "osType": "Linux",
    "osVersion": "Ubuntu 20.04",
    "department": "技术部",
    "cpuUsage": 0,
    "memoryUsage": 0,
    "diskUsage": 0,
    "usedMemory": 0,
    "usedDisk": 0,
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-10-01 12:00:00",
    "updateTime": "2023-10-01 12:00:00"
  }
}
```

### 2.3 编辑服务器

**接口路径**：`/server/edit`

**请求方法**：POST

**功能描述**：编辑服务器信息

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 服务器ID |
| name | String | 是 | 服务器名称 |
| ip | String | 是 | IP地址 |
| port | Integer | 是 | 端口号 |
| username | String | 是 | 登录用户名 |
| password | String | 是 | 登录密码 |
| osType | String | 是 | 操作系统类型 |
| osVersion | String | 是 | 操作系统版本 |
| department | String | 是 | 所属部门 |

**响应数据**：

```json
{
  "success": true,
  "message": "编辑服务器成功",
  "data": {
    "id": 1,
    "name": "服务器1",
    "ip": "192.168.1.1",
    "port": 22,
    "username": "admin",
    "osType": "Linux",
    "osVersion": "Ubuntu 20.04",
    "department": "技术部",
    "cpuUsage": 50.5,
    "memoryUsage": 60.2,
    "diskUsage": 70.3,
    "usedMemory": 4096,
    "usedDisk": 102400,
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-09-01 00:00:00",
    "updateTime": "2023-10-01 12:00:00"
  }
}
```

### 2.4 删除服务器

**接口路径**：`/server/delete/{id}`

**请求方法**：GET

**功能描述**：删除服务器

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 服务器ID |

**响应数据**：

```json
{
  "success": true,
  "message": "删除服务器成功",
  "data": null
}
```

### 2.5 查看服务器详情

**接口路径**：`/server/detail/{id}`

**请求方法**：GET

**功能描述**：查看服务器详细信息

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 服务器ID |

**响应数据**：

```json
{
  "success": true,
  "message": "获取服务器详情成功",
  "data": {
    "id": 1,
    "name": "服务器1",
    "ip": "192.168.1.1",
    "port": 22,
    "username": "admin",
    "osType": "Linux",
    "osVersion": "Ubuntu 20.04",
    "department": "技术部",
    "cpuUsage": 50.5,
    "memoryUsage": 60.2,
    "diskUsage": 70.3,
    "usedMemory": 4096,
    "usedDisk": 102400,
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-09-01 00:00:00",
    "updateTime": "2023-09-15 00:00:00",
    "services": [
      {
        "id": 1,
        "name": "应用1",
        "type": "web",
        "status": "running",
        "contactPerson": "John Doe",
        "contactPhone": "1234567890",
        "lastCheckTime": "2023-10-01 11:59:00"
      }
    ]
  }
}
```

## 3. 应用管理API

### 3.1 获取应用列表

**接口路径**：`/app/list`

**请求方法**：GET

**功能描述**：获取所有应用的列表

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取应用列表成功",
  "data": [
    {
      "id": 1,
      "name": "应用1",
      "type": "web",
      "status": "running",
      "server": {
        "id": 1,
        "name": "服务器1"
      },
      "contactPerson": "John Doe",
      "contactPhone": "1234567890",
      "description": "测试应用",
      "lastCheckTime": "2023-10-01 12:00:00",
      "createTime": "2023-09-01 00:00:00",
      "updateTime": "2023-09-15 00:00:00"
    }
  ]
}
```

### 3.2 添加应用

**接口路径**：`/app/add`

**请求方法**：POST

**功能描述**：添加新的应用

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| name | String | 是 | 应用名称 |
| type | String | 是 | 应用类型 |
| serverId | Long | 是 | 服务器ID |
| contactPerson | String | 是 | 负责人 |
| contactPhone | String | 是 | 联系电话 |
| description | String | 否 | 描述信息 |

**响应数据**：

```json
{
  "success": true,
  "message": "添加应用成功",
  "data": {
    "id": 1,
    "name": "应用1",
    "type": "web",
    "status": "running",
    "server": {
      "id": 1,
      "name": "服务器1"
    },
    "contactPerson": "John Doe",
    "contactPhone": "1234567890",
    "description": "测试应用",
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-10-01 12:00:00",
    "updateTime": "2023-10-01 12:00:00"
  }
}
```

### 3.3 编辑应用

**接口路径**：`/app/edit`

**请求方法**：POST

**功能描述**：编辑应用信息

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 应用ID |
| name | String | 是 | 应用名称 |
| type | String | 是 | 应用类型 |
| serverId | Long | 是 | 服务器ID |
| contactPerson | String | 是 | 负责人 |
| contactPhone | String | 是 | 联系电话 |
| description | String | 否 | 描述信息 |

**响应数据**：

```json
{
  "success": true,
  "message": "编辑应用成功",
  "data": {
    "id": 1,
    "name": "应用1",
    "type": "web",
    "status": "running",
    "server": {
      "id": 1,
      "name": "服务器1"
    },
    "contactPerson": "John Doe",
    "contactPhone": "1234567890",
    "description": "测试应用",
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-09-01 00:00:00",
    "updateTime": "2023-10-01 12:00:00"
  }
}
```

### 3.4 删除应用

**接口路径**：`/app/delete/{id}`

**请求方法**：GET

**功能描述**：删除应用

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 应用ID |

**响应数据**：

```json
{
  "success": true,
  "message": "删除应用成功",
  "data": null
}
```

### 3.5 查看应用详情

**接口路径**：`/app/detail/{id}`

**请求方法**：GET

**功能描述**：查看应用详细信息

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 应用ID |

**响应数据**：

```json
{
  "success": true,
  "message": "获取应用详情成功",
  "data": {
    "id": 1,
    "name": "应用1",
    "type": "web",
    "status": "running",
    "server": {
      "id": 1,
      "name": "服务器1"
    },
    "contactPerson": "John Doe",
    "contactPhone": "1234567890",
    "description": "测试应用",
    "lastCheckTime": "2023-10-01 12:00:00",
    "createTime": "2023-09-01 00:00:00",
    "updateTime": "2023-09-15 00:00:00",
    "nodes": [
      {
        "id": 1,
        "name": "节点1",
        "nodeIp": "192.168.1.1",
        "nodePort": 8080,
        "status": "running",
        "healthStatus": "healthy",
        "lastCheckTime": "2023-10-01 11:59:00"
      }
    ]
  }
}
```

### 3.6 保存监测配置

**接口路径**：`/app/monitorConfig`

**请求方法**：POST

**功能描述**：保存应用的监测配置

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 否 | 配置ID（编辑时必填） |
| serviceId | Long | 是 | 应用ID |
| name | String | 是 | 配置名称 |
| monitorType | String | 是 | 监测类型 |
| apiUrl | String | 否 | API监测URL |
| apiMethod | String | 否 | API请求方法 |
| checkCommand | String | 否 | 命令行监测命令 |
| checkInterval | Integer | 是 | 监测间隔 |
| timeout | Integer | 是 | 超时时间 |
| expectedStatusCode | String | 否 | 预期状态码 |
| expectedContent | String | 否 | 预期响应内容 |
| expectedReturnCode | String | 否 | 预期返回码 |
| expectedOutput | String | 否 | 预期输出 |
| failureThreshold | Integer | 是 | 失败阈值 |
| enabled | Boolean | 是 | 是否启用 |

**响应数据**：

```json
{
  "success": true,
  "message": "保存监测配置成功",
  "data": {
    "id": 1,
    "name": "API监测",
    "serviceId": 1,
    "monitorType": "api",
    "apiUrl": "http://localhost:8080/health",
    "apiMethod": "GET",
    "checkInterval": 60,
    "timeout": 5000,
    "expectedStatusCode": "200",
    "failureThreshold": 3,
    "enabled": true
  }
}
```

### 3.7 保存处置策略

**接口路径**：`/app/disposalStrategy`

**请求方法**：POST

**功能描述**：保存应用的处置策略

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 否 | 策略ID（编辑时必填） |
| serviceId | Long | 是 | 应用ID |
| restartCommand | String | 是 | 重启命令 |
| restartUser | String | 是 | 执行用户 |
| restartTimeout | Integer | 是 | 重启超时时间 |
| autoRestart | Boolean | 是 | 是否自动重启 |
| failureThreshold | Integer | 是 | 失败阈值 |

**响应数据**：

```json
{
  "success": true,
  "message": "保存处置策略成功",
  "data": {
    "id": 1,
    "serviceId": 1,
    "restartCommand": "systemctl restart app",
    "restartUser": "root",
    "restartTimeout": 30000,
    "autoRestart": true,
    "failureThreshold": 3
  }
}
```

### 3.8 保存通知配置

**接口路径**：`/app/notificationConfig`

**请求方法**：POST

**功能描述**：保存应用的通知配置

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 否 | 配置ID（编辑时必填） |
| serviceId | Long | 是 | 应用ID |
| notificationType | String | 是 | 通知类型 |
| recipients | String | 是 | 接收人 |
| enabled | Boolean | 是 | 是否启用 |

**响应数据**：

```json
{
  "success": true,
  "message": "保存通知配置成功",
  "data": {
    "id": 1,
    "serviceId": 1,
    "notificationType": "email",
    "recipients": "admin@example.com",
    "enabled": true
  }
}
```

## 4. 服务守护API

### 4.1 获取守护看板

**接口路径**：`/daemon/dashboard`

**请求方法**：GET

**功能描述**：获取守护看板数据

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取守护看板成功",
  "data": {
    "runningCount": 10,
    "errorCount": 2,
    "stoppedCount": 1,
    "services": [
      {
        "id": 1,
        "name": "应用1",
        "type": "web",
        "status": "running",
        "server": {
          "id": 1,
          "name": "服务器1"
        },
        "lastCheckTime": "2023-10-01 12:00:00"
      }
    ]
  }
}
```

### 4.2 重启服务

**接口路径**：`/daemon/restartService/{id}`

**请求方法**：POST

**功能描述**：重启应用服务

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 服务ID |

**响应数据**：

```json
{
  "success": true,
  "message": "服务重启成功",
  "data": null
}
```

### 4.3 重启节点

**接口路径**：`/daemon/restartNode/{id}`

**请求方法**：POST

**功能描述**：重启应用节点

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 节点ID |

**响应数据**：

```json
{
  "success": true,
  "message": "节点重启成功",
  "data": null
}
```

### 4.4 执行监测

**接口路径**：`/daemon/executeMonitor/{id}`

**请求方法**：POST

**功能描述**：执行应用监测

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| id | Long | 是 | 服务ID |

**响应数据**：

```json
{
  "success": true,
  "message": "监测执行完成，成功: 1, 失败: 0",
  "data": null
}
```

### 4.5 获取状态统计

**接口路径**：`/daemon/api/statusCounts`

**请求方法**：GET

**功能描述**：获取应用状态统计

**请求参数**：无

**响应数据**：

```json
{
  "running": 10,
  "error": 2,
  "stopped": 1
}
```

## 5. 日志管理API

### 5.1 搜索日志

**接口路径**：`/logs/search`

**请求方法**：POST

**功能描述**：搜索日志

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|-------|------|------|------|
| serviceName | String | 否 | 应用名称 |
| serverName | String | 否 | 服务器名称 |
| logType | String | 否 | 日志类型 |
| startTime | Date | 否 | 开始时间 |
| endTime | Date | 否 | 结束时间 |

**响应数据**：

```json
{
  "success": true,
  "message": "搜索日志成功",
  "data": {
    "monitorResults": [
      {
        "id": 1,
        "checkTime": "2023-10-01 12:00:00",
        "status": "success",
        "responseTime": 100,
        "actualStatusCode": 200,
        "service": {
          "id": 1,
          "name": "应用1"
        }
      }
    ],
    "handlingRecords": [
      {
        "id": 1,
        "handlingTime": "2023-10-01 11:59:00",
        "actionType": "restart",
        "status": "success",
        "executionTime": 5000,
        "service": {
          "id": 1,
          "name": "应用1"
        }
      }
    ],
    "notificationRecords": [
      {
        "id": 1,
        "notificationTime": "2023-10-01 11:58:00",
        "notificationType": "email",
        "status": "success",
        "recipients": "admin@example.com",
        "service": {
          "id": 1,
          "name": "应用1"
        }
      }
    ]
  }
}
```

### 5.2 获取监测日志

**接口路径**：`/logs/monitor`

**请求方法**：GET

**功能描述**：获取监测日志

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取监测日志成功",
  "data": [
    {
      "id": 1,
      "checkTime": "2023-10-01 12:00:00",
      "status": "success",
      "responseTime": 100,
      "actualStatusCode": 200,
      "errorMessage": null,
      "service": {
        "id": 1,
        "name": "应用1"
      }
    }
  ]
}
```

### 5.3 获取处理日志

**接口路径**：`/logs/handling`

**请求方法**：GET

**功能描述**：获取处理日志

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取处理日志成功",
  "data": [
    {
      "id": 1,
      "handlingTime": "2023-10-01 11:59:00",
      "actionType": "restart",
      "status": "success",
      "executionTime": 5000,
      "actionDetails": "Executing restart command: systemctl restart app",
      "errorMessage": null,
      "service": {
        "id": 1,
        "name": "应用1"
      }
    }
  ]
}
```

### 5.4 获取通知日志

**接口路径**：`/logs/notification`

**请求方法**：GET

**功能描述**：获取通知日志

**请求参数**：无

**响应数据**：

```json
{
  "success": true,
  "message": "获取通知日志成功",
  "data": [
    {
      "id": 1,
      "notificationTime": "2023-10-01 11:58:00",
      "notificationType": "email",
      "status": "success",
      "recipients": "admin@example.com",
      "subject": "Service Alert: 应用1 - restart",
      "content": "Event: restart\nMessage: Service restarted due to consecutive failures: 3\nService: 应用1\nStatus: running",
      "errorMessage": null,
      "service": {
        "id": 1,
        "name": "应用1"
      }
    }
  ]
}
```

## 6. 错误码定义

| 错误码 | 描述 |
|-------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 7. 示例请求

### 7.1 添加服务器示例

```bash
curl -X POST http://localhost:8080/server/add \
  -H "Content-Type: application/json" \
  -d '{
    "name": "服务器1",
    "ip": "192.168.1.1",
    "port": 22,
    "username": "admin",
    "password": "password",
    "osType": "Linux",
    "osVersion": "Ubuntu 20.04",
    "department": "技术部"
  }'
```

### 7.2 添加应用示例

```bash
curl -X POST http://localhost:8080/app/add \
  -H "Content-Type: application/json" \
  -d '{
    "name": "应用1",
    "type": "web",
    "serverId": 1,
    "contactPerson": "John Doe",
    "contactPhone": "1234567890",
    "description": "测试应用"
  }'
```

### 7.3 保存监测配置示例

```bash
curl -X POST http://localhost:8080/app/monitorConfig \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": 1,
    "name": "API监测",
    "monitorType": "api",
    "apiUrl": "http://localhost:8080/health",
    "apiMethod": "GET",
    "checkInterval": 60,
    "timeout": 5000,
    "expectedStatusCode": "200",
    "failureThreshold": 3,
    "enabled": true
  }'
```

### 7.4 重启服务示例

```bash
curl -X POST http://localhost:8080/daemon/restartService/1
```

## 8. 总结

本文档详细描述了应用系统守护管理系统的API接口设计，包括服务器管理、应用管理、服务守护和日志管理等模块的接口定义。通过这些API接口，系统可以实现对服务器资源和应用服务的全生命周期监控与管理，确保应用服务的稳定运行。

所有API接口均返回标准化的JSON格式响应，包含操作是否成功、操作结果描述和返回的数据。接口设计遵循RESTful风格，使用HTTP方法区分不同的操作类型。

系统的API接口设计考虑了扩展性和可维护性，支持与现有系统的集成，满足不同场景的需求。
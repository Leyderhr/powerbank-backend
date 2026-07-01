# 状态说明

<a href="./markdown/state-describe.png" target="_black"><img src="./markdown/state-describe.png" style="height: 400px"></a><br>

**data.messageInfo.step - 消息进度**
- SEND: 发送  REPLY: 回复

**data.messageInfo.state - 消息状态**
- true: 成功（表示发送命令有回复，不代表充电宝弹出成功）
- false: 失败（查看 -> messageInfo.errorCode）

**data.messageInfo.errorCode - 消息错误码**
- SEND_OFFLINE: 设备离线
- SEND_TIMEOUT: 发送命令超时
- SEND_UNKNOW_ERROR: 发送命令未知错误
- PROCESSING: 等待命令回复
- REPLY_TIMEOUT: 命令回复超时（超过30秒）
- REPLY_UNKNOW_ERROR: 命令回复未知错误

**data.xxxReply.success - 设备回复结果**

| 场景   | 属性                          | 说明                      |
|------|-----------------------------|-------------------------|
| 查询机柜 | data.checkReply.success     | true: 查询成功  false: 查询失败 |
| 仓位弹出 | data.popupHoleReply.success | true: 弹出成功  false: 弹出失败 |
| SN弹出 | data.popupSnReply.success     | true: 弹出成功  false: 弹出失败 |


**data.success - 总状态**
- true: 成功（data.messageInfo.state = true AND data.xxxReply.success = true）
- false:失败（查看 -> data.errorCode）

**data.errorCode - 总错误码**
- SEND_OFFLINE: 设备离线
- SEND_TIMEOUT: 发送命令超时
- SEND_UNKNOW_ERROR: 发送命令未知错误
- PROCESSING: 等待命令回复
- REPLY_TIMEOUT: 命令回复超时（超过30秒）
- REPLY_UNKNOW_ERROR: 命令回复未知错误
- MESSAGE_NOT_FOUND("消息ID过期或不存在")
- DEVICE_FAILURE("设备操控失败")

| 场景         | 消息进度<br>messageInfo.step | 消息状态<br>messageInfo.state | 消息错误码<br>messageInfo.errorCode | 设备弹出结果<br>xxxReply.success | 总状态<br>data.success | 总错误码<br>data.errorCode |
|------------|--------------------------|---------------------------|--------------------------------|----------------------------|---------------------|------------------------|
| 设备离线       | SEND                     | false                     | SEND_OFFLINE                   | xxxReply = null            | false               | SEND_OFFLINE           |
| 发送命令超时     | SEND                     | false                     | SEND_TIMEOUT                   | xxxReply = null            | false               | SEND_TIMEOUT           |
| 发送命令未知错误   | SEND                     | false                     | SEND_UNKNOW_ERROR              | xxxReply = null            | false               | SEND_UNKNOW_ERROR      |
| 发送命令成功     | SEND                     | false                     | PROCESSING                     | xxxReply = null            | false               | PROCESSING             |
| 命令回复超时     | REPLY                    | false                     | REPLY_TIMEOUT                  | xxxReply = null            | false               | REPLY_TIMEOUT          |
| 命令回复未知错误   | REPLY                    | false                     | REPLY_UNKNOW_ERROR             | xxxReply = null            | false               | REPLY_UNKNOW_ERROR     |
| 消息ID过期或不存在 | messageInfo = null       |   messageInfo = null                        | messageInfo = null             | xxxReply = null                      | false               | MESSAGE_NOT_FOUND      |
| 充电宝弹出失败    |  REPLY                        |  true                         | null                           | false                      | false               | DEVICE_FAILURE         |
| 充电宝弹出成功    |  REPLY                        | true                      | null                           | true                       | true                | null                   |



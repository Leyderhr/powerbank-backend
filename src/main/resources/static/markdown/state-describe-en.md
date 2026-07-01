# Status description

<a href="./markdown/state-describe.png" target="_black"><img src="./markdown/state-describe.png" style="height: 400px"></a><br>

**data.messageInfo.step - Message progress**
- SEND: Send REPLY: Reply

**data.messageInfo.state - Message status**
- true: Success (indicates that the send command has a reply, not that the power bank pops up successfully)
- false: Failure (check -> messageInfo.errorCode)

**data.messageInfo.errorCode - Message error code**
- SEND_OFFLINE: Device offline
- SEND_TIMEOUT: Send command timeout
- SEND_UNKNOW_ERROR: Send command unknown error
- PROCESSING: Waiting for command reply
- REPLY_TIMEOUT: Command reply timeout (more than 30 seconds)
- REPLY_UNKNOW_ERROR: Command reply unknown error

**data.xxxReply.success - Device reply result**

| Scenario | Attribute | Description |
|------|-----------------------------|-------------------------|
| Query cabinet | data.checkReply.success | true: Query successful false: Query failed |
| Position pop-up | data.popupHoleReply.success | true: Pop-up successful false: Pop-up failed |
| SN pop-up | data.popupSnReply.success | true: Pop-up successful false: Pop-up failed |

**data.success - Total status**
- true: Success (data.messageInfo.state = true AND data.xxxReply.success = true)
- false: Failure (check -> data.errorCode)

**data.errorCode - Total error code**
- SEND_OFFLINE: Device offline
- SEND_TIMEOUT: Send command timeout
- SEND_UNKNOW_ERROR: Send command unknown error
- PROCESSING: Waiting for command reply
- REPLY_TIMEOUT: Command reply timeout (more than 30 seconds)
- REPLY_UNKNOW_ERROR: Command reply unknown error
- MESSAGE_NOT_FOUND("Message ID expired or does not exist")
- DEVICE_FAILURE("Device control failed")

| Scenario | Message progress<br>messageInfo.step | Message status<br>messageInfo.state | Message error code<br>messageInfo.errorCode | Device pop-up result<br>xxxReply.success | Total status<br>data.success | Total error code<br>data.errorCode |
|------------|--------------------------|---------------------------|--------------------------------|----------------------------|---------------------|------------------------|
| Device offline | SEND | false | SEND_OFFLINE | xxxReply = null | false | SEND_OFFLINE |
| Send command timeout | SEND | false | SEND_TIMEOUT | xxxReply = null | false | SEND_TIMEOUT |
| Send command unknown error | SEND | false | SEND_UNKNOW_ERROR | xxxReply = null | false | SEND_UNKNOW_ERROR |
| Send command successful | SEND | false | PROCESSING | xxxReply = null | false | PROCESSING |
| Command reply timeout | REPLY | false | REPLY_TIMEOUT | xxxReply = null | false | REPLY_TIMEOUT |
| Command reply unknown error | REPLY | false | REPLY_UNKNOW_ERROR | xxxReply = null | false | REPLY_UNKNOW_ERROR |
| Message ID expired or does not exist | messageInfo = null | messageInfo = null | messageInfo = null | xxxReply = null | false | MESSAGE_NOT_FOUND |
| Power bank pop-up failed | REPLY | true | null | false | false | DEVICE_FAILURE |
| Power bank pop-up succeeded | REPLY | true | null | true | true | null |
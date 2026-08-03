import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """            val localResponse = localCommandEngine.processQuery(query)
            if (localResponse != null) {
                // Execute local actions
                for (actionObj in localResponse.actionList) {
                    executeAction(actionObj.action, actionObj.parameter, localResponse)
                }
                if (localResponse.responseText.isNotEmpty()) {
                    addMessage(localResponse.responseText, false)
                    voiceManager.speak(localResponse.responseText)
                }
                return@launch
            }"""

replacement = """            val localResponse = localCommandEngine.processQuery(query)
            if (localResponse != null) {
                var localBlocked = false
                for (actionObj in localResponse.actionList) {
                    val risk = securityManager.evaluateRisk(actionObj.action)
                    if (securityManager.requiresConfirmation(risk)) {
                        securityManager.pendingAction = com.example.modules.PendingAction(actionObj.action, actionObj.parameter, risk, localResponse)
                        val confirmMsg = "Sir, this action requires confirmation. Do you want me to proceed with ${actionObj.action}?"
                        addMessage(confirmMsg, false)
                        voiceManager.speak(confirmMsg)
                        _status.value = JarvisStatus.IDLE
                        localBlocked = true
                        break
                    }
                }
                
                if (!localBlocked) {
                    for (actionObj in localResponse.actionList) {
                        val risk = securityManager.evaluateRisk(actionObj.action)
                        securityManager.logAction(actionObj.action, actionObj.parameter, risk, "EXECUTED")
                        executeAction(actionObj.action, actionObj.parameter, localResponse)
                    }
                    if (localResponse.responseText.isNotEmpty()) {
                        addMessage(localResponse.responseText, false)
                        voiceManager.speak(localResponse.responseText)
                    }
                }
                return@launch
            }"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)

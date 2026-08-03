import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """            // Execute multiple actions
            for (actionObj in aiResponse.actionList) {
                executeAction(actionObj.action, actionObj.parameter, aiResponse)
                delay(500) // Small delay between actions
            }
            
            // Legacy single action support just in case
            if (aiResponse.actionList.isEmpty() && aiResponse.memoryCategory != null) {
                executeAction("SAVE_MEMORY", "", aiResponse)
            }
            
            addMessage(aiResponse.responseText, false)
            voiceManager.speak(aiResponse.responseText)"""

replacement = """            // Check security for actions
            var blockedBySecurity = false
            for (actionObj in aiResponse.actionList) {
                val risk = securityManager.evaluateRisk(actionObj.action)
                if (securityManager.requiresConfirmation(risk)) {
                    securityManager.pendingAction = com.example.modules.PendingAction(actionObj.action, actionObj.parameter, risk, aiResponse)
                    val confirmMsg = "Sir, this action requires confirmation. Do you want me to proceed with ${actionObj.action}?"
                    addMessage(confirmMsg, false)
                    voiceManager.speak(confirmMsg)
                    _status.value = JarvisStatus.IDLE
                    blockedBySecurity = true
                    break
                }
            }
            
            if (!blockedBySecurity && aiResponse.actionList.isEmpty() && aiResponse.memoryCategory != null) {
                 val risk = securityManager.evaluateRisk("SAVE_MEMORY")
                 if (securityManager.isSensitiveMemory(aiResponse.memoryKey, aiResponse.memoryValue)) {
                      val blockMsg = "I cannot store sensitive information like passwords or banking details sir."
                      addMessage(blockMsg, false)
                      voiceManager.speak(blockMsg)
                      securityManager.logAction("SAVE_MEMORY", "BLOCKED_SENSITIVE", com.example.modules.RiskLevel.HIGH, "BLOCKED")
                      blockedBySecurity = true
                 } else if (securityManager.requiresConfirmation(risk)) {
                    securityManager.pendingAction = com.example.modules.PendingAction("SAVE_MEMORY", "", risk, aiResponse)
                    val confirmMsg = "Do you want me to save this memory sir?"
                    addMessage(confirmMsg, false)
                    voiceManager.speak(confirmMsg)
                    _status.value = JarvisStatus.IDLE
                    blockedBySecurity = true
                 }
            }
            
            if (!blockedBySecurity) {
                // Execute multiple actions safely
                for (actionObj in aiResponse.actionList) {
                    val risk = securityManager.evaluateRisk(actionObj.action)
                    securityManager.logAction(actionObj.action, actionObj.parameter, risk, "EXECUTED")
                    executeAction(actionObj.action, actionObj.parameter, aiResponse)
                    delay(500) // Small delay between actions
                }
                if (aiResponse.actionList.isEmpty() && aiResponse.memoryCategory != null) {
                    val risk = securityManager.evaluateRisk("SAVE_MEMORY")
                    securityManager.logAction("SAVE_MEMORY", "", risk, "EXECUTED")
                    executeAction("SAVE_MEMORY", "", aiResponse)
                }
                addMessage(aiResponse.responseText, false)
                voiceManager.speak(aiResponse.responseText)
            }"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)

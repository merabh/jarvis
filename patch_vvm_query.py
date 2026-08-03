import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    private fun processUserQuery(query: String) {
        _status.value = JarvisStatus.THINKING
        
        viewModelScope.launch {"""

replacement = """    private fun processUserQuery(query: String) {
        _status.value = JarvisStatus.THINKING
        
        viewModelScope.launch {
            // Check for pending security confirmations
            if (securityManager.pendingAction != null) {
                val p = securityManager.pendingAction!!
                val lowerQ = query.lowercase().trim()
                if (lowerQ == "yes" || lowerQ.contains("yes") || lowerQ.contains("continue") || lowerQ.contains("do it")) {
                    securityManager.pendingAction = null
                    securityManager.logAction(p.actionType, p.parameters, p.riskLevel, "CONFIRMED")
                    executeAction(p.actionType, p.parameters, p.originalResponse)
                    
                    val resText = p.originalResponse.responseText
                    if (resText.isNotEmpty()) {
                        addMessage(resText, false)
                        voiceManager.speak(resText)
                    } else {
                        addMessage("Action confirmed and executed.", false)
                        voiceManager.speak("Action confirmed and executed.")
                    }
                    _status.value = JarvisStatus.IDLE
                    return@launch
                } else if (lowerQ == "no" || lowerQ.contains("no") || lowerQ.contains("cancel") || lowerQ.contains("stop")) {
                    securityManager.pendingAction = null
                    securityManager.logAction(p.actionType, p.parameters, p.riskLevel, "DENIED")
                    addMessage("Action cancelled.", false)
                    voiceManager.speak("Action cancelled.")
                    _status.value = JarvisStatus.IDLE
                    return@launch
                }
            }
"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)

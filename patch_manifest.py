import re

with open("app/src/main/AndroidManifest.xml", "r") as f:
    content = f.read()

target = """    <uses-permission android:name="android.permission.INTERNET" />"""
replacement = """    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />"""
content = content.replace(target, replacement)

target2 = """    </application>
</manifest>"""
replacement2 = """        <receiver
            android:name=".receivers.BootReceiver"
            android:enabled="true"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
            </intent-filter>
        </receiver>
    </application>
</manifest>"""
content = content.replace(target2, replacement2)

with open("app/src/main/AndroidManifest.xml", "w") as f:
    f.write(content)

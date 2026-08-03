import re

with open("app/src/main/java/com/example/db/MemoryDatabase.kt", "r") as f:
    content = f.read()

target = """@Database(entities = [MemoryEntity::class, RoutineEntity::class, KnowledgeEntity::class, CommandEntity::class], version = 4, exportSchema = false)
abstract class MemoryDatabase : RoomDatabase() {"""

replacement = """@Database(entities = [MemoryEntity::class, RoutineEntity::class, KnowledgeEntity::class, CommandEntity::class, SecurityLogEntity::class], version = 5, exportSchema = false)
abstract class MemoryDatabase : RoomDatabase() {"""

content = content.replace(target, replacement)

target2 = """    abstract fun commandDao(): CommandDao"""

replacement2 = """    abstract fun commandDao(): CommandDao
    abstract fun securityLogDao(): SecurityLogDao"""

content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/db/MemoryDatabase.kt", "w") as f:
    f.write(content)

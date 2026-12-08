package com.w1zxt.fitbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF101510)
private val Panel = Color(0xFF1B241D)
private val Lime = Color(0xFFB8F36B)
private val Muted = Color(0xFFB7C2B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FitBuddyApp() }
    }
}

private data class UserProfile(
    val age: Int,
    val heightCm: Int,
    val weightKg: Int,
    val pullUps: Int,
    val level: String,
    val goal: String,
    val equipment: String
)

private data class Exercise(val name: String, val dose: String, val tip: String)
private data class WorkoutDay(val title: String, val subtitle: String, val exercises: List<Exercise>)
private data class WorkoutPlan(
    val title: String,
    val frequency: String,
    val explanation: String,
    val days: List<WorkoutDay>,
    val extraActivity: String,
    val safetyNote: String
)

@Composable
private fun FitBuddyApp() {
    var age by rememberSaveable { mutableStateOf("13") }
    var height by rememberSaveable { mutableStateOf("172") }
    var weight by rememberSaveable { mutableStateOf("75") }
    var pullUps by rememberSaveable { mutableStateOf("2") }
    var level by rememberSaveable { mutableStateOf("Начинающий") }
    var goal by rememberSaveable { mutableStateOf("Подтянутое тело") }
    var equipment by rememberSaveable { mutableStateOf("Гантели дома") }
    var error by rememberSaveable { mutableStateOf("") }
    var plan by remember { mutableStateOf<WorkoutPlan?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            onPrimary = Color(0xFF17210D),
            secondary = Color(0xFF8DD6C3),
            background = Night,
            surface = Panel,
            onSurface = Color(0xFFEAF1E7),
            onBackground = Color(0xFFEAF1E7)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Header()
                SectionCard(title = "ТВОЙ ПРОФИЛЬ", subtitle = "Укажи параметры — FitBuddy соберёт подходящий план.") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberField("Возраст", age, { age = it }, Modifier.weight(1f), "лет")
                        NumberField("Рост", height, { height = it }, Modifier.weight(1f), "см")
                        NumberField("Вес", weight, { weight = it }, Modifier.weight(1f), "кг")
                    }
                    NumberField("Подтягивания сейчас", pullUps, { pullUps = it }, Modifier.fillMaxWidth(), "раз")
                    Text(
                        "Рост и вес сохраняются в анкете, но не используются для назначения веса гантелей, калорий или похудения.",
                        color = Muted, fontSize = 12.sp
                    )
                }
                SectionCard(title = "УРОВЕНЬ И ЦЕЛЬ") {
                    ChoiceGroup("Опыт", listOf("Начинающий", "Есть опыт"), level) { level = it }
                    ChoiceGroup("Цель", listOf("Подтянутое тело", "Сила", "Выносливость"), goal) { goal = it }
                    ChoiceGroup("Оборудование", listOf("Только вес тела", "Гантели дома", "Гантели + турник", "Зал"), equipment) { equipment = it }
                }
                Button(
                    onClick = {
                        val a = age.toIntOrNull()
                        val h = height.toIntOrNull()
                        val w = weight.toIntOrNull()
                        val p = pullUps.toIntOrNull()
                        error = when {
                            a == null || a !in 10..99 -> "Укажи возраст от 10 до 99 лет."
                            h == null || h !in 100..230 -> "Проверь рост: допустимо 100–230 см."
                            w == null || w !in 20..250 -> "Проверь вес: допустимо 20–250 кг."
                            p == null || p !in 0..50 -> "Укажи количество подтягиваний от 0 до 50."
                            else -> ""
                        }
                        if (error.isEmpty()) {
                            plan = buildPlan(UserProfile(a!!, h!!, w!!, p!!, level, goal, equipment))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color(0xFF17210D))
                ) {
                    Text("ПОДОБРАТЬ ТРЕНИРОВКУ", fontWeight = FontWeight.Bold)
                }
                if (error.isNotEmpty()) Text(error, color = Color(0xFFFF9B91), fontSize = 13.sp)
                plan?.let { WorkoutResult(it, age.toIntOrNull() ?: 13, height, weight, pullUps) }
                Text(
                    "FitBuddy — помощник для планирования активности, а не медицинская рекомендация. При боли, головокружении или плохом самочувствии остановись и скажи взрослому.",
                    color = Muted, fontSize = 11.sp, lineHeight = 16.sp
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("FITBUDDY", color = Lime, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
        Text("Тренируйся\nв своём темпе.", color = Color(0xFFF0F5ED), fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
        Text("Персональный план для дома и зала — без гонки за чужими результатами.", color = Muted, fontSize = 14.sp)
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
            content()
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier, suffix: String) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.filter(Char::isDigit).take(3)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            trailingIcon = { Text(suffix, color = Muted, fontSize = 11.sp) },
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChoiceGroup(title: String, choices: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, color = Muted, fontSize = 12.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            choices.forEach { choice ->
                FilterChip(selected = selected == choice, onClick = { onSelect(choice) }, label = { Text(choice, fontSize = 12.sp) })
            }
        }
    }
}

@Composable
private fun WorkoutResult(plan: WorkoutPlan, age: Int, height: String, weight: String, pullUps: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("ТВОЙ ПЛАН", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF243323)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(plan.title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(plan.frequency, color = Lime, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(plan.explanation, color = Color(0xFFD4DED0), fontSize = 13.sp, lineHeight = 19.sp)
                Text("Профиль: $age лет · $height см · $weight кг · подтягивания: $pullUps", color = Muted, fontSize = 11.sp)
            }
        }
        plan.days.forEach { day ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(day.title, color = Lime, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(day.subtitle, color = Muted, fontSize = 12.sp)
                    day.exercises.forEachIndexed { index, exercise ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text((index + 1).toString() + ".", color = Lime, fontWeight = FontWeight.Bold)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(exercise.name, color = Color(0xFFEAF1E7), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(exercise.dose, color = Lime, fontSize = 12.sp)
                                Text(exercise.tip, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        SectionCard(title = "МЕЖДУ ТРЕНИРОВКАМИ") {
            Text(plan.extraActivity, color = Color(0xFFEAF1E7), fontSize = 13.sp, lineHeight = 19.sp)
        }
        SectionCard(title = "БЕЗОПАСНОСТЬ") {
            Text(plan.safetyNote, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private fun buildPlan(profile: UserProfile): WorkoutPlan {
    val youth = profile.age <= 15
    val beginner = profile.level == "Начинающий"
    val sets = if (youth || beginner) "1–2 подхода" else "2 подхода"
    val homeDumbbells = profile.equipment.contains("Гантели") || profile.equipment == "Зал"
    val hasBar = profile.equipment == "Гантели + турник"

    val rowExercise = if (homeDumbbells) {
        Exercise("Тяга лёгкой гантели с опорой", "$sets × 8–12 на руку", "Только лёгкий вес, плавное движение и контроль взрослого; не используй тяжёлые гантели.")
    } else {
        Exercise("Сведение лопаток лёжа на животе", "$sets × 8–10", "Поднимай руки без рывков, не прогибай поясницу.")
    }
    val pullExercise = if (hasBar) {
        Exercise("Подтягивания с помощью ног", "2 × 2–4", "Только контролируемые повторения, без раскачки и попыток на максимум.")
    } else {
        Exercise("Bird dog", "$sets × 6–8 на сторону", "Вытягивай противоположные руку и ногу, удерживая корпус ровно.")
    }

    val dayA = WorkoutDay(
        title = "Тренировка A · всё тело",
        subtitle = "Разминка 5–7 минут. Двигайся спокойно, оставляй запас сил.",
        exercises = listOf(
            Exercise("Приседания без веса", "$sets × 8–12", "Комфортная глубина, колени направлены по линии носков."),
            Exercise("Отжимания от стены или устойчивой опоры", "$sets × 6–10", "Выбери высоту, на которой сохраняется ровное положение тела."),
            rowExercise,
            Exercise("Ягодичный мостик", "$sets × 10–12", "Поднимай таз без переразгибания поясницы."),
            Exercise("Dead bug", "$sets × 6–8 на сторону", "Поясница остаётся спокойно прижатой к полу.")
        )
    )
    val dayB = WorkoutDay(
        title = "Тренировка B · всё тело",
        subtitle = "Разминка 5–7 минут. Между силовыми днями оставляй минимум 48 часов.",
        exercises = listOf(
            Exercise("Выпады назад с опорой", "$sets × 6–8 на ногу", "Сначала без гантелей; держись за устойчивую опору при необходимости."),
            Exercise("Отжимания от стены или опоры", "$sets × 6–10", "Не проваливай плечи и не задерживай дыхание."),
            pullExercise,
            Exercise("Подъёмы на носки", "$sets × 10–15", "Делай медленно, держась за опору."),
            Exercise("Bird dog", "$sets × 6–8 на сторону", "Работай без спешки, сохраняя равновесие.")
        )
    )

    val goalText = when (profile.goal) {
        "Сила" -> "Цель — освоить технику и постепенно улучшать качество повторений, а не поднимать максимальный вес."
        "Выносливость" -> "Добавь в удобные дни 10–20 минут приятной активности дома: танцы, ходьбу на месте или подвижную игру."
        else -> "Для подтянутой формы важны регулярное движение, силовые навыки, сон и полноценное питание. Не нужно худеть или ограничивать еду."
    }
    val ageText = if (youth) {
        "Для возраста до 16 лет: две лёгкие силовые тренировки в неделю под наблюдением родителя или квалифицированного тренера. Рост и масса тела не определяют вес гантелей."
    } else {
        "Начинай с лёгкой нагрузки, сохраняй правильную технику и увеличивай объём постепенно. При сомнениях попроси тренера проверить движения."
    }
    val safety = if (youth) {
        "Используй только лёгкие гантели, если взрослый проверил технику и разрешил их применение. Не делай максимальные подъёмы, не тренируйся до отказа и не пытайся быстро менять вес тела. При боли, головокружении или необычной одышке остановись и сообщи взрослому. Если есть травма или заболевание, сначала обсуди план с родителем и врачом."
    } else {
        "Не тренируйся через боль. Останавливайся при головокружении или плохом самочувствии. При травмах или заболеваниях согласуй нагрузку со специалистом."
    }

    val pullUpNote = if (profile.pullUps <= 2) {
        "Подтягивания пока не обязательны: сначала укрепи базовые движения."
    } else {
        "Учитываем твой текущий уровень подтягиваний и постепенно развиваем силу."
    }

    return WorkoutPlan(
        title = if (youth) "Стартовый план для подростка" else "Стартовый план",
        frequency = if (youth) "2 силовые тренировки в неделю" else "2–3 силовые тренировки в неделю",
        explanation = "$goalText $pullUpNote",
        days = listOf(dayA, dayB),
        extraActivity = if (profile.goal == "Выносливость") {
            "Выбирай активность, которая нравится: танцы, шаги на месте, велосипед или подвижные игры. Начинай с комфортной продолжительности."
        } else {
            "В остальные дни подойдут танцы, прогулки, подвижные игры или велосипед. Не обязательно делать отдельную тренировку каждый день."
        },
        safetyNote = "$ageText $safety"
    )
}

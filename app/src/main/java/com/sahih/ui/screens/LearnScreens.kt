package com.sahih.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahih.AppViewModel
import com.sahih.i18n.tr
import com.sahih.ui.components.BigButton
import com.sahih.ui.components.IconBadge
import com.sahih.ui.components.InfoCard
import com.sahih.ui.components.SahihScreen
import com.sahih.ui.components.SecondaryButton
import com.sahih.ui.theme.Calm
import com.sahih.ui.theme.CalmSoft
import com.sahih.ui.theme.Danger
import com.sahih.ui.theme.DangerSoft
import com.sahih.ui.theme.InkMuted
import com.sahih.ui.theme.Navy
import com.sahih.ui.theme.Warn

/** Learn tab: lesson list with completed marks (FR09.3) and a link to Scam alerts. */
@Composable
fun LearnScreen(vm: AppViewModel, onLesson: (String) -> Unit, onAlerts: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(tr("Belajar", "Learn"), style = MaterialTheme.typography.displaySmall, color = Navy)
        Text(tr("Pelajaran pendek dan kuiz 3 soalan.", "Short lessons and a 3-question quiz."), style = MaterialTheme.typography.bodyLarge, color = InkMuted)
        Lessons.all.forEach { l ->
            val done = l.id in vm.settings.completedLessons
            InfoCard(Modifier.clickable { onLesson(l.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(l.icon, Navy, size = 60)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(l.title), style = MaterialTheme.typography.titleMedium)
                        if (done) Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Calm, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Selesai", "Completed"), color = Calm, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        SecondaryButton(tr("Amaran penipuan terkini", "Latest scam alerts"), onAlerts, icon = Icons.Filled.Campaign)
    }
}

/** FR09.1: one picture lesson, one short sentence per page. */
@Composable
fun LessonScreen(vm: AppViewModel, id: String, onBack: () -> Unit, onQuiz: () -> Unit) {
    val lesson = Lessons.byId(id) ?: return
    var page by rememberSaveable { mutableIntStateOf(0) }
    val text = tr(lesson.slides[page])
    SahihScreen(tr(lesson.title), onBack, speakText = text, onSpeak = vm::speak) {
        IconBadge(lesson.icon, if (page == lesson.slides.lastIndex) Calm else Warn, size = 120)
        Text(tr("Halaman ${page + 1} daripada ${lesson.slides.size}", "Page ${page + 1} of ${lesson.slides.size}"), color = InkMuted, style = MaterialTheme.typography.labelMedium)
        Text(text, style = MaterialTheme.typography.headlineSmall)
        if (page < lesson.slides.lastIndex) {
            BigButton(tr("Seterusnya", "Next"), { page++ }, icon = Icons.AutoMirrored.Filled.ArrowForward)
        } else {
            BigButton(tr("Mula kuiz", "Start the quiz"), onQuiz, icon = Icons.Filled.Quiz)
        }
        if (page > 0) SecondaryButton(tr("Sebelum", "Previous"), { page-- })
    }
}

/** FR09.2-FR09.3: three questions, the answer and why after each, then mark completed. */
@Composable
fun QuizScreen(vm: AppViewModel, id: String, onDone: () -> Unit) {
    val lesson = Lessons.byId(id) ?: return
    var qi by rememberSaveable { mutableIntStateOf(0) }
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }

    if (finished) {
        val msg = tr("Tahniah! Anda jawab $score daripada ${lesson.quiz.size} dengan betul.", "Well done! You got $score out of ${lesson.quiz.size} right.")
        SahihScreen(tr("Kuiz selesai", "Quiz done"), onDone, speakText = msg, onSpeak = vm::speak) {
            IconBadge(Icons.Filled.CheckCircle, Calm, size = 120)
            Text(msg, style = MaterialTheme.typography.headlineSmall)
            BigButton(tr("Kembali ke Belajar", "Back to Learn"), onDone)
        }
        return
    }

    val q = lesson.quiz[qi]
    SahihScreen(tr("Kuiz: soalan ${qi + 1}/3", "Quiz: question ${qi + 1}/3"), onDone, speakText = tr(q.q), onSpeak = vm::speak) {
        Text(tr(q.q), style = MaterialTheme.typography.headlineSmall)
        q.options.forEachIndexed { i, opt ->
            val color = when {
                picked == null -> Navy
                i == q.correct -> Calm
                i == picked -> Danger
                else -> InkMuted
            }
            BigButton(tr(opt), { if (picked == null) { picked = i; if (i == q.correct) score++ } }, color = color)
        }
        picked?.let { p ->
            InfoCard(color = if (p == q.correct) CalmSoft else DangerSoft) {
                Text(if (p == q.correct) tr("Betul!", "Correct!") else tr("Belum tepat.", "Not quite."), style = MaterialTheme.typography.titleMedium)
                Text(tr(q.why), style = MaterialTheme.typography.bodyLarge)
            }
            BigButton(if (qi < lesson.quiz.lastIndex) tr("Soalan seterusnya", "Next question") else tr("Lihat markah", "See my score"), {
                if (qi < lesson.quiz.lastIndex) { qi++; picked = null } else {
                    finished = true
                    vm.update { it.copy(completedLessons = it.completedLessons + lesson.id) }
                }
            }, icon = Icons.AutoMirrored.Filled.ArrowForward)
        }
    }
}

package com.example.antiporn

data class QuizQuestion(
    val text: String,
    val options: List<String>
)

object AppStrings {
    fun getConsentTitle(lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) "Сувора правда та дозволи" else "Згода та дозволи"
        "en" -> if (is18Plus) "Brutal Truth & Permissions" else "Consent & Permissions"
        else -> if (is18Plus) "Жестокая правда и разрешения" else "Согласие и разрешения"
    }

    fun getConsentText(lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) {
            "Цей софт допоможе тобі вибити мотлох з порнозалежності.\n\n" +
                    "• Спецможливості: потрібні ТІЛЬКИ ЩОБ ловити порнуху в браузері і закривати цей пиздець.\n" +
                    "• Галерея та Звук: вибереш сам свою жорстку картинку і орання для блокування.\n" +
                    "• Без найобки: жодні дані НЕ надсилаються в інтернет. Усе залишається на твоєму телефоні."
        } else {
            "Додаток AntiPorn допоможе вам позбутися порнозалежності.\n\n" +
                    "• Спеціальні можливості: використовуються ТІЛЬКИ для виявлення порно-сайтів у браузері та запобігання зриву.\n" +
                    "• Галерея та Аудіо: доступ для вибору вашого фото та звуку блокування.\n" +
                    "• Конфіденційність: усі дані залишаються ТІЛЬКИ на вашому пристрої. Нічого не передається в інтернет."
        }
        "en" -> if (is18Plus) {
            "This app will help you beat the shit out of your porn addiction.\n\n" +
                    "• Accessibility Service: Used ONLY to catch porn bullshit in your browser and kill it.\n" +
                    "• Gallery & Sound: Pick your own badass picture and screaming sound for blocking.\n" +
                    "• No bullshit: Zero data goes online. Everything stays on your damn phone."
        } else {
            "The AntiPorn app helps you break free from porn addiction.\n\n" +
                    "• Accessibility Service: Used ONLY to detect porn sites in browsers and prevent relapses.\n" +
                    "• Gallery & Audio: Access to choose your custom blocking photo and sound.\n" +
                    "• Privacy: Everything stays ONLY on your device. Nothing is sent online."
        }
        else -> if (is18Plus) {
            "Этот софт поможет тебе выбить дерьмо из порнозависимости.\n\n" +
                    "• Спецвозможности: нужны ТОЛЬКО ЧТОБЫ ловить порнуху в браузере и закрывать этот пиздец.\n" +
                    "• Галерея и Звук: выберешь сам свою жёсткую картинку и оранье для блокировки.\n" +
                    "• Без наебалова: никакие данные НЕ отправляются в инет. Всё остаётся на твоей трубе."
        } else {
            "Приложение AntiPorn поможет вам избавиться от порнозависимости.\n\n" +
                    "• Специальные возможности: используются ТОЛЬКО для обнаружения порно-сайтов в браузере и предотвращения срыва.\n" +
                    "• Галерея и Аудио: доступ для выбора вашей картинки и звука блокировки.\n" +
                    "• Конфиденциальность: все данные остаются ТОЛЬКО на вашем устройстве. Никакие данные не передаются в интернет."
        }
    }

    fun getAgreeButton(lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) "Погнали, я в темі" else "Я погоджуюсь"
        "en" -> if (is18Plus) "Fuck yeah, I agree" else "I Agree"
        else -> if (is18Plus) "Погнали, я в теме" else "Я согласен"
    }

    fun getQuizQuestions(lang: String, is18Plus: Boolean): List<QuizQuestion> = when (lang) {
        "uk" -> if (is18Plus) {
            listOf(
                QuizQuestion("Як часто ти дрочиш на порнуху?", listOf("Кожен сука день", "Пару-трійку разів на тиждень", "Рідко, коли припече", "Майже не дрочу")),
                QuizQuestion("Намагався зав'язати з цією хуйнею?", listOf("Дохуя разів, усе марно", "Кілька разів пробував", "Один раз ризикнув", "Ніколи не намагався")),
                QuizQuestion("Твої мізки та життя вже спеклися від цієї херні?", listOf("Пиздець як спеклися", "Поволі перетворююсь на овоч", "Іноді накриває", "Зовсім похуй, тримаюся")),
                QuizQuestion("Що найчастіше провокує зрив?", listOf("Стрес та хуйовий настрій", "Нудьга та нічний час", "Самотність удома", "Візуальний тригер у соцмережах"))
            )
        } else {
            listOf(
                QuizQuestion("Як часто ви дивитесь порнографію?", listOf("Щодня", "Кілька разів на тиждень", "Рідко", "Майже ніколи")),
                QuizQuestion("Чи пробували ви покінчити з цією звичкою?", listOf("Багато разів", "Кілька разів", "Один раз", "Жодного разу")),
                QuizQuestion("Чи заважає ця звичка вашому особистому життю та продуктивності?", listOf("Дуже сильно", "Помітно", "Іноді", "Ні")),
                QuizQuestion("Що найчастіше викликає бажання подивитися порно?", listOf("Стрес та втома", "Нудьга та вільний час", "Самотність увечері", "Випадкові тригери"))
            )
        }
        "en" -> if (is18Plus) {
            listOf(
                QuizQuestion("How fucking often do you watch porn?", listOf("Every single fucking day", "A few times a week", "Rarely", "Almost fucking never")),
                QuizQuestion("Tried quitting this bullshit before?", listOf("Tons of times, failed every time", "A couple of times", "Once", "Never fucking tried")),
                QuizQuestion("Is this crap frying your brain and daily life?", listOf("Fucking totally fried", "Turning into a brain-dead zombie", "Sometimes gets bad", "Nah, I'm holding up fine")),
                QuizQuestion("What triggers your relapses the most?", listOf("Stress & shitty mood", "Boredom late at night", "Being alone at home", "Random triggers on social media"))
            )
        } else {
            listOf(
                QuizQuestion("How often do you watch porn?", listOf("Every day", "A few times a week", "Rarely", "Almost never")),
                QuizQuestion("Have you tried to quit before?", listOf("Many times", "A few times", "Once", "Never")),
                QuizQuestion("Does it interfere with your focus or relationship?", listOf("Extremely", "Noticeably", "Sometimes", "Not at all")),
                QuizQuestion("What is your primary relapse trigger?", listOf("Stress & fatigue", "Boredom & spare time", "Loneliness at night", "Random social media triggers"))
            )
        }
        else -> if (is18Plus) {
            listOf(
                QuizQuestion("Как часто ты дрочишь на порнуху?", listOf("Каждый сука день", "Пару-тройку раз в неделю", "Редко, когда припрёт", "Почти не дрочу")),
                QuizQuestion("Пытался завязать с этой хуйнёй?", listOf("Дохуя раз, всё впустую", "Пару раз пробовал", "Один раз дерзнул", "Никогда не пытался")),
                QuizQuestion("Твои мозги и жизнь уже спеклись от этой херни?", listOf("Пиздец как спеклись", "Потихоньку превращаюсь в овощ", "Иногда накрывает", "Вообще похуй, держусь")),
                QuizQuestion("Что чаще всего провоцирует срыв?", listOf("Стресс и хреновое настроение", "Скука и ночное время", "Одиночество дома", "Случайные триггеры в соцсетях"))
            )
        } else {
            listOf(
                QuizQuestion("Как часто вы смотрите порнографию?", listOf("Каждый день", "Несколько раз в неделю", "Редко", "Почти никогда")),
                QuizQuestion("Пробовали ли вы завязать с этой привычкой?", listOf("Много раз", "Несколько раз", "Один раз", "Ни разу")),
                QuizQuestion("Мешает ли эта привычка вашей личной жизни и продуктивносты?", listOf("Очень сильно", "Заметно", "Иногда", "Нет")),
                QuizQuestion("Что чаще всего вызывает желание посмотреть порно?", listOf("Стресс и усталость", "Скука и свободное время", "Одиночество вечером", "Случайные триггеры"))
            )
        }
    }

    fun getQuizResult(score: Int, lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) {
            if (score >= 3) "Повний пиздець! Залежність тримає тебе за яйця. Пора вириватися з цього мотлоху!"
            else if (score >= 1) "Ти на межі пиздеця, чувак. Збирай яйця в кулак і тисни до переможного!"
            else "Ніхуйово! Мізки ще на місці. Захист увімкнено, не просирай результат!"
        } else {
            if (score >= 3) "Залежність має сильний вплив. AntiPorn стане вашим надійним захистом на шляху до свободи!"
            else if (score >= 1) "Є над чим попрацювати. Головне — ви усвідомили проблему і робите крок до її вирішення!"
            else "У вас чудовий рівень самоконтролю! AntiPorn допоможе втримати цей результат."
        }
        "en" -> if (is18Plus) {
            if (score >= 3) "Total shitshow! Addiction has you by the balls. Time to break out of this crap!"
            else if (score >= 1) "You're on the edge of a clusterfuck. Grab your balls and push through!"
            else "Fuck yeah! Brain's still intact. Defense active, don't fuck it up!"
        } else {
            if (score >= 3) "Addiction has a strong grip right now. AntiPorn will be your shield to break free!"
            else if (score >= 1) "There's room for improvement, but recognizing the issue is the big first step!"
            else "You have great self-control! AntiPorn will help you stay on track."
        }
        else -> if (is18Plus) {
            if (score >= 3) "Полный пиздец! Зависимость держит тебя за яйца. Пора вырываться из этого дерьма!"
            else if (score >= 1) "Ты на грани пиздеца, чувак. Собирай яйца в кулак и жми до победного!"
            else "Нихуёво! Мозги ещё на месте. Защита включена, не просри результат!"
        } else {
            if (score >= 3) "Зависимость оказывает сильное влияние. AntiPorn станет вашей надежной защитой на пути к свободе!"
            else if (score >= 1) "Есть над чем поработать. Главное — вы осознали проблему и делаете шаг к её решению!"
            else "У вас отличный уровень самоконтроля! AntiPorn поможет удержать этот результат."
        }
    }

    fun getStreakMessage(streak: Int, lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) {
            if (streak == 1) "О, їбать, перший день? Це ніхуйово. Усе починається з першого дня."
            else "День $streak. Красава, сука! Не дрочи далі, тримай яйця в кулаку!"
        } else {
            if (streak == 1) "День 1. Гарний початок. Пам'ятай, заради чого ти почав."
            else "День $streak. Чудова робота! Кожен день робить тебе сильнішим."
        }
        "en" -> if (is18Plus) {
            if (streak == 1) "Oh fuck yeah, Day 1? That's fucking solid. Everything starts with day one."
            else "Day $streak. Fuck yeah! Stay strong, don't jerk off and keep your balls of steel!"
        } else {
            if (streak == 1) "Day 1. Good start. Remember why you started."
            else "Day $streak. Great job! Every single day makes you stronger."
        }
        else -> if (is18Plus) {
            if (streak == 1) "О, ебать, первый день? Это нихуёво. Всё начинается с первого дня."
            else "День $streak. Красава, сука! Не дрочи дальше, держи яйца в кулаке!"
        } else {
            if (streak == 1) "День 1. Хорошее начало. Помни, ради чего ты начал."
            else "День $streak. Отличная работа! Каждый день делает тебя сильнее."
        }
    }

    fun getStreakResetMessage(lang: String, is18Plus: Boolean): String = when (lang) {
        "uk" -> if (is18Plus) "Блядь, стався зрив? Забудь це лайно, піднімай дупу і погнали знову!"
        else "Зрив — це не кінець шляху. Вставай і починай знову!"
        "en" -> if (is18Plus) "Dammit, had a relapse? Forget that shit, get off your ass and restart!"
        else "A relapse isn't the end. Stand up and restart!"
        else -> if (is18Plus) "Блядь, произошёл срыв? Забудь это дерьмо, поднимай задницу и погнали заново!"
        else "Срыв — не конец пути. Поднимайся и начинай заново!"
    }
}

package com.luka.vokabeltrainer

import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luka.vokabeltrainer.Vocabulary
import com.luka.vokabeltrainer.ui.theme.VokabelTrainerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VokabelTrainerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class Screen {
    HOME,
    VOCAB_LIST,
    ADD_VOCAB,
    QUIZ,
    FINISHED
}

@Composable
fun Greeting(
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var userBackside by remember { mutableStateOf("") }
    var index by remember { mutableStateOf(0) }
    var currentScore by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var highScore by remember { mutableStateOf(0) }
    var highScorePassed by remember { mutableStateOf(false) }
    var correctAnswer by remember { mutableStateOf(0) }
    var wrongAnswer by remember { mutableStateOf(0) }
    var clickedAlready by remember { mutableStateOf(false)}

    val vocabList = remember {
        val savedVocabs = VocabularyStore.loadVocabs(context)
        if (savedVocabs != null) {
            mutableStateListOf(*savedVocabs.toTypedArray())
        } else {
            mutableStateListOf(
                Vocabulary("Hallo", "Hello", "Englisch"),
                Vocabulary("Bitte", "Please", "Englisch"),
                Vocabulary("Danke", "Thank you", "Englisch"),
                Vocabulary("Ja", "Yes", "Englisch"),
                Vocabulary("Nein", "No", "Englisch"),
                Vocabulary("Guten Morgen", "Good morning", "Englisch"),
                Vocabulary("Auf Wiedersehen", "Goodbye", "Englisch"),
                Vocabulary("Entschuldigung", "Excuse me", "Englisch"),
                Vocabulary("Wie geht es dir?", "How are you?", "Englisch")
            )
        }
    }

    when (currentScreen) {

        Screen.HOME -> {
            HomeScreen(
                onNavigateToVocabList = { currentScreen = Screen.VOCAB_LIST},
                onNavigateToQuiz = {currentScreen = Screen.QUIZ},
                modifier = Modifier
            )

        }

        Screen.VOCAB_LIST -> {
            VocabScreen(
                vocabList = vocabList,
                onDeleteVocab = { vocabulary ->
                    vocabList.remove(vocabulary)
                    VocabularyStore.saveVocabs(context, vocabList)
                },
                onNavigateToAddVocab = { currentScreen = Screen.ADD_VOCAB },
                onNavigateToHomeScreen = { currentScreen = Screen.HOME },
                modifier = modifier
            )
        }

        Screen.ADD_VOCAB -> {
            AddVocabScreen(
                onAddVocab = { vocabulary ->
                    vocabList.add(vocabulary)
                    VocabularyStore.saveVocabs(context, vocabList)
                },
                onNavigateToVocabList = { currentScreen = Screen.VOCAB_LIST},
                modifier = Modifier
            )

        }

        Screen.QUIZ -> {
            QuizScreen(
                vocabList = vocabList,
                onNavigateToHomeScreen = { currentScreen = Screen.HOME },
                onNavigateToFinishedScreen = { score, correct, wrong ->
                    currentScore = score
                    correctAnswer = correct
                    wrongAnswer = wrong
                    if (currentScore > highScore) {
                        highScore = currentScore
                        highScorePassed = true
                    }
                    currentScreen = Screen.FINISHED
                },
                modifier = Modifier
            )

        }

        Screen.FINISHED ->{
            FinishedScreen(
                currentScore = currentScore,
                highScore = highScore,
                highScorePassed = highScorePassed,
                correctAnswer = correctAnswer,
                wrongAnswer = wrongAnswer,
                onNavigateToHomeScreen = {
                    index = 0
                    currentScreen = Screen.HOME
                    highScorePassed = false
                    currentScore = 0
                    finished = false
                    correctAnswer = 0
                    wrongAnswer = 0
                },
                modifier = modifier
            )

        }

    }
}

@Composable
fun HomeScreen(
    onNavigateToVocabList: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    modifier: Modifier = Modifier

){
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Vokabel Trainer",
            fontSize = 40.sp

        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                onNavigateToVocabList()
            },
            modifier = Modifier
                .height(100.dp)
                .width(250.dp)
        ) {
            Text(
                text = "Vokabeln",
                fontSize = 30.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                onNavigateToQuiz()
            },
            modifier = Modifier
                .height(100.dp)
                .width(250.dp)

        ) {
            Text(
                text = "Abfragen",
                fontSize = 30.sp
            )
        }

    }

}

@Composable
fun VocabScreen(
    vocabList: List<Vocabulary>,
    onDeleteVocab: (Vocabulary) -> Unit,
    onNavigateToAddVocab: () -> Unit,
    onNavigateToHomeScreen: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Vokabeln",
            fontSize = 40.sp
        )

        LazyColumn(
            modifier = Modifier.weight(0.7f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            items(vocabList) { vocabulary ->
                var isClicked by rememberSaveable() { mutableStateOf(false) }

                Card(
                    border = BorderStroke(1.5.dp, Color.Blue),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Cyan
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 6.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(150.dp)
                        .padding(vertical = 6.dp)
                        .clickable { isClicked = !isClicked }
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.98f)
                    ) {

                        Button(
                            onClick = {
                                onDeleteVocab(vocabulary)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text(
                                text = "-",
                                fontSize = 30.sp
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {

                            if (!isClicked) {
                                Text(
                                    text = vocabulary.frontSide,
                                    fontSize = 35.sp
                                )
                            } else {
                                Text(
                                    text = vocabulary.backSide,
                                    fontSize = 35.sp
                                )
                            }

                        }

                        Text(
                            text = vocabulary.category,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                        )


                    }
                }

            }

        }

        Spacer(modifier = Modifier.height(30.dp))

        Row() {
            Button(
                onClick = {
                    onNavigateToAddVocab()
                },
            ) {
                Text(
                    text = "+",
                    fontSize = 50.sp
                )
            }

            Spacer(modifier = Modifier.width(50.dp))

            Button(
                onClick = {
                    onNavigateToHomeScreen()
                },
                modifier = Modifier
                    .width(150.dp)
                    .height(75.dp)
            ) {
                Text(
                    text = "Zurück",
                    fontSize = 20.sp
                )
            }

        }

    }
}

@Composable
fun AddVocabScreen(
    onAddVocab: (Vocabulary) -> Unit,
    onNavigateToVocabList: () -> Unit,
    modifier: Modifier = Modifier
){
    var frontSide by remember { mutableStateOf("") }
    var backSide by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Kateikarte Hinzufügen",
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = frontSide,
            onValueChange = { frontSide = it },
            label = { Text("Vorderseite") },
            modifier = Modifier
                .fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = backSide,
            onValueChange = { backSide = it },
            label = { Text("Rückseite") },
            modifier = Modifier
                .fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Gruppe") },
            modifier = Modifier
                .fillMaxWidth(0.8f)
        )


        Spacer(modifier = Modifier.height(100.dp))

        Button(
            onClick = {
                onAddVocab(Vocabulary(frontSide.trim(), backSide.trim(), category))

                frontSide = ""
                backSide = ""
                onNavigateToVocabList()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
            modifier = Modifier
                .width(200.dp)
                .height(75.dp)
        ) {
            Text(
                text = "Hinzufügen",
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun QuizScreen(
    vocabList: List<Vocabulary>,
    onNavigateToHomeScreen: () -> Unit,
    onNavigateToFinishedScreen: (score: Int, correct: Int, wrong: Int) -> Unit,
    modifier: Modifier = Modifier
){

    var userBackside by remember { mutableStateOf("") }
    var index by remember { mutableStateOf(0) }
    var currentScore by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var highScore by remember { mutableStateOf(0) }
    var highScorePassed by remember { mutableStateOf(false) }
    var correctAnswer by remember { mutableStateOf(0) }
    var wrongAnswer by remember { mutableStateOf(0) }
    var clickedAlready by remember { mutableStateOf(false)}
    if (vocabList.isNotEmpty()){

        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            var isCorrect by remember { mutableStateOf(false) }
            var checkButtonIsClicked by remember { mutableStateOf(false) }

            var currentVocab = vocabList[index]

            Spacer(modifier = Modifier.height(50.dp))

            Card(
                border = BorderStroke(1.5.dp, Color.Blue),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Cyan
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(200.dp)
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${currentVocab.frontSide}",
                        fontSize = 40.sp
                    )

                }

            }

            Card(
                border = BorderStroke(1.5.dp, Color.Blue),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Cyan
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(200.dp)
                    .padding(vertical = 8.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    OutlinedTextField(
                        value = userBackside,
                        onValueChange = { newText -> userBackside = newText },
                        label = { Text("Rückseite") }
                    )

                }

            }

            if (!clickedAlready){
                Button(
                    onClick = {
                        if(userBackside != ""){
                            clickedAlready = true
                            checkButtonIsClicked = true
                        }
                        if (userBackside.trim() == currentVocab.backSide){
                            isCorrect = true
                            currentScore = currentScore +1
                            correctAnswer = correctAnswer +1

                        }else{
                            wrongAnswer = wrongAnswer +1
                        }

                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(100.dp)
                ) {
                    Text(
                        text = "Überprüfen",
                        fontSize = 30.sp
                    )
                }
            }



            if (checkButtonIsClicked){


                if (isCorrect && userBackside != ""){
                    Text(
                        text = "Richtig!",
                        fontSize = 35.sp
                    )


                } else if (userBackside != currentVocab.backSide && userBackside != ""){
                    Text(
                        text = "Falsch",
                        fontSize = 35.sp
                    )
                    Text(
                        text = "Lösung: ${currentVocab.backSide}",
                        fontSize = 35.sp
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        isCorrect = false
                        checkButtonIsClicked = false
                        clickedAlready = false
                        userBackside = ""
                        if(index < vocabList.lastIndex){
                            index ++
                        }else{
                            finished = true
                        }
                        if (finished){
                            if (currentScore > highScore){
                                highScore = currentScore
                                highScorePassed = true
                            }

                            onNavigateToFinishedScreen(currentScore, correctAnswer, wrongAnswer)

                        }
                    },
                    modifier = Modifier
                        .width(250.dp)
                        .height(100.dp)
                ) {
                    Text(
                        text = "Weiter",
                        fontSize = 30.sp
                    )
                }
            }

        }

    }else{
        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(200.dp))
            Text(
                text = "Keine Vokabeln vorhanden",
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.height(100.dp))

            Button(
                onClick = {
                    onNavigateToHomeScreen()
                },
                modifier = Modifier
                    .height(100.dp)
                    .width(200.dp)

            ) {
                Text(
                    text = "zurück",
                    fontSize = 25.sp
                )
            }
        }
    }
}

@Composable
fun FinishedScreen(
    currentScore: Int,
    highScore: Int,
    highScorePassed: Boolean,
    correctAnswer: Int,
    wrongAnswer: Int,
    onNavigateToHomeScreen: () -> Unit,
    modifier: Modifier = Modifier

){
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Fertig!",
            fontSize = 45.sp
        )

        Spacer(modifier = Modifier.height(150.dp))

        Text(
            text = "Punkte: $currentScore",
            fontSize = 35.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        if (highScorePassed){
            Text(
                text = "Neuer Highscore!",
                fontSize = 40.sp
            )
        }

        Text(
            text = "Highscore: $highScore",
            fontSize = 35.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "Richtige Antworten: $correctAnswer",
            fontSize = 35.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "Falsche Antworten: $wrongAnswer",
            fontSize = 35.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        Button(
            onClick = {
                onNavigateToHomeScreen()
            },
            modifier = Modifier
                .height(100.dp)
                .width(200.dp)

        ) {
            Text(
                text = "Beenden",
                fontSize = 25.sp
            )
        }

    }
}





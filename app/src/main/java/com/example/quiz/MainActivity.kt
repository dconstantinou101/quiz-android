package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quiz.ui.theme.QuizTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

data class QuizQuestion(
    val questionText: String,
    val correctAnswer: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    App()
                }

            }
        }
    }
}

@Composable
fun App(){
    val navController = rememberNavController()

    val questions = listOf(
        QuizQuestion("Name the third rock from the sun", "Earth"),
        QuizQuestion("What is the name of the White Wizard from Lord of the Rings", "Gandalf")
    )

    var score by remember { mutableStateOf(0) }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onStartQuiz = {
                    score = 0
                    navController.navigate("question/0")
                }
            )
        }
        composable("question/{questionIndex}") { backStackEntry ->
            val questionIndex = backStackEntry.arguments
                ?.getString("questionIndex")
                ?.toIntOrNull() ?: 0
            QuizScreen(
                question = questions[questionIndex],
                onAnswerSubmit = { isCorrect ->
                    if (isCorrect) {
                        score++
                    }

                    val nextQuestionIndex = questionIndex + 1
                    if (nextQuestionIndex < questions.size) {
                        navController.navigate("question/$nextQuestionIndex")
                    } else {
                        navController.navigate("result")
                    }
                }
            )

        }
        composable("result") {
            DetailsScreen(
                score = score,
                totalQuestions = questions.size,
                onPlayAgain = {
                    navController.navigate("home")
                }

            )
        }
    }
}

@Composable
fun HomeScreen(
    onStartQuiz: ()-> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quiz Master",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onStartQuiz
        ) {
            Text("Start Quiz")
        }
    }

}
@Composable()
fun QuizScreen(
    question: QuizQuestion,
    onAnswerSubmit: (Boolean)-> Unit
) {
    var userAnswer by remember {mutableStateOf("")}
    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center

    ) {
        Text(
            text = question.questionText,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = userAnswer,
            onValueChange = {userAnswer = it},
            label = {Text("Enter your answer")}
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val isCorrect = userAnswer
                    .trim()
                    .equals(question.correctAnswer, ignoreCase = true)
                onAnswerSubmit(isCorrect)
            }


        ) {
            Text("Submit answer")
        }
    }
}

@Composable()
fun DetailsScreen(
    score: Int,
    totalQuestions: Int,
    onPlayAgain: ()-> Unit
) {
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    )
    {
        Text(
            text = "Quiz over",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "You got $score out of $totalQuestions questions correct."

        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPlayAgain
        ){
            Text("Home")
        }
    }
}

//@Composable
//fun QuizLayout() {
//    val question = "What is the meaning of life?"
//    val correctAnswer = "Number 42"
//
//    var userAnswer by remember { mutableStateOf("") }
//    var resultMessage by remember { mutableStateOf("") }
//
//    Column(
//        modifier = Modifier
//            .statusBarsPadding()
//            .padding(horizontal = 40.dp)
//            .safeDrawingPadding(),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ){
//        Text(
//            text = "What is the meaning of life?"
//        )
//
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        TextField(
//            value = userAnswer,
//            onValueChange = {newText ->
//              userAnswer = newText
//            },
//            label = {Text("Type your answer")}
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Button(
//            onClick = {
//                resultMessage =
//                    if(userAnswer.trim().equals(correctAnswer, ignoreCase = true)){
//                        "Correct answer!"
//                    } else {
//                        "Wrong answer :-("
//                    }
//            }
//        ) {
//            Text("Submit")
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Text(text = resultMessage)
//    }
//
//}

@Preview(showBackground = true)
@Composable
fun QuizPreview() {
    QuizTheme {
        HomeScreen(
            onStartQuiz={}
        )
    }
}
package com.example.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.ui.theme.CounterTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CounterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SlotMachineScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SlotMachineScreen(modifier: Modifier = Modifier) {
    var count1 by remember { mutableIntStateOf(0) }
    var count2 by remember { mutableIntStateOf(0) }
    var count3 by remember { mutableIntStateOf(0) }

    var job1: Job? by remember { mutableStateOf(null) }
    var job2: Job? by remember { mutableStateOf(null) }
    var job3: Job? by remember { mutableStateOf(null) }

    val coroutine = rememberCoroutineScope()

    var stopCount by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    var statusMessage by remember { mutableStateOf("Ready") }

    fun getImage(count: Int): Int {
        return when (count) {
            0 -> R.drawable.cherry
            1 -> R.drawable.grape
            2 -> R.drawable.pear
            3 -> R.drawable.strawberry
            else -> R.drawable.cherry
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxSize()
    ) {
        Text("Slot Machine!", fontSize = 48.sp, modifier = Modifier.padding(top = 40.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            Image(
                painter = painterResource(id = getImage(count1)),
                contentDescription = "Slot 1",
                modifier = Modifier.size(100.dp).padding(8.dp)
            )
            Image(
                painter = painterResource(id = getImage(count2)),
                contentDescription = "Slot 2",
                modifier = Modifier.size(100.dp).padding(8.dp)
            )
            Image(
                painter = painterResource(id = getImage(count3)),
                contentDescription = "Slot 3",
                modifier = Modifier.size(100.dp).padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (!isRunning) {
                    isRunning = true
                    stopCount = 0
                    statusMessage = "Spinning..."

                    job1 = coroutine.launch(Dispatchers.Default) {
                        while (isActive) {
                            delay(500)
                            count1 = (count1 + 1) % 4
                        }
                    }
                    job2 = coroutine.launch(Dispatchers.Default) {
                        while (isActive) {
                            delay(700)
                            count2 = (count2 + 1) % 4
                        }
                    }
                    job3 = coroutine.launch(Dispatchers.Default) {
                        while (isActive) {
                            delay(900)
                            count3 = (count3 + 1) % 4
                        }
                    }
                } else {
                    stopCount++
                    when (stopCount) {
                        1 -> job1?.cancel()
                        2 -> job2?.cancel()
                        3 -> {
                            job3?.cancel()
                            isRunning = false
                            statusMessage = if (count1 == count2 && count2 == count3) {
                                "🎉 You Win!"
                            } else {
                                "Try Again!"
                            }
                        }
                    }
                }
            },
            modifier = Modifier.padding(40.dp)
        ) {
            Text(if (!isRunning) "Start" else "Stop")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(statusMessage, fontSize = 36.sp, color = when (statusMessage) {
            "🎉 You Win!" -> Color.Green
            "Try Again!" -> Color.Red
            else -> Color.Black
        })
    }
}
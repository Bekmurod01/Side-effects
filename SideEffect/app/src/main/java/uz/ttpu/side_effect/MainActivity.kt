package uz.ttpu.side_effect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import uz.ttpu.side_effect.ui.theme.SideEffectTheme
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import android.util.Log
import androidx.compose.ui.Alignment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SideEffectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SideEffectTheme {
        Greeting("Android")
    }
}
@Composable
fun LandingScreenOld(
    onTimeout: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
}
@Composable
fun LandingScreenNew(
    onTimeout: () -> Unit
) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)

    LaunchedEffect(Unit) {
        delay(2000)
        currentOnTimeout()
    }
}
@Composable
fun SplashTestScreen() {

    var version by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            version++
        }
    }

    LandingScreenOld(
        onTimeout = {
            Log.d("SplashTest", "Old version: v$version")
        }
    )

    LandingScreenNew(
        onTimeout = {
            Log.d("SplashTest", "New version: v$version")
        }
    )

    Column(modifier = Modifier.padding(24.dp)) {
        Text("Current version: v$version")
    }
}

@Composable
fun SnackbarHomeScreen(
    onNavigate: () -> Unit
) {
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Button(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Hello! This is a Snackbar."
                        )
                    }
                }
            ) {
                Text("Show Snackbar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigate
            ) {
                Text("Go to Second Screen")
            }
        }
    }
}


@Composable
fun LifecycleLogger() {

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            when (event) {
                Lifecycle.Event.ON_START -> {
                    Log.d("LifecycleLogger", "ON_START")
                }

                Lifecycle.Event.ON_STOP -> {
                    Log.d("LifecycleLogger", "ON_STOP")
                }

                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        Log.d("LifecycleLogger", "Observer added")

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)

            Log.d("LifecycleLogger", "Observer removed")
        }
    }
}


//**Question 1 — Side-effects**
//
//A side-effect is an operation that changes something outside the composable UI, such as loading data, sending analytics, saving information, or registering a listener.
//
//The composable body is a dangerous place for side-effects because Compose can execute it many times during recomposition. Recomposition can happen whenever the state changes, and some composition attempts can be cancelled or restarted. As a result, the same operation might run multiple times or run even when the composition is not successfully applied.
//
//An effect is a controlled way to perform side-effects outside the normal composable execution, following the lifecycle of the Composition.
//
//Data loading belongs in the ViewModel because the ViewModel manages the screen's data and business logic. The UI should display the state provided by the ViewModel and send user events back to it. This follows unidirectional data flow.

//**Question 2 — Effect APIs**
//
// I want to...  API
// Call a suspend function while the composable is in the Composition  `LaunchedEffect`
// Launch a coroutine from a callback such as onClick  `rememberCoroutineScope`
// Read the latest value inside an effect without restarting it  `rememberUpdatedState`
// Register a listener and remove it afterwards  `DisposableEffect`
// Publish Compose state to code Compose does not manage  `SideEffect`
// Turn Flow, LiveData or RxJava into Compose State  `produceState`
// Recompose less often than the input changes  `derivedStateOf`
// Turn Compose State into a Flow  `snapshotFlow`

//**Question 3 — LaunchedEffect**
//**1. When does the effect start?**
//The effect starts when the composable enters the Composition. It runs the coroutine and waits for the specified delay before starting the pulse animation.
//**2. What happens when pulseRateMs changes from 3000 to 1000?**
//Because `pulseRateMs` is the key of LaunchedEffect, changing it cancels the previous effect and starts a new one. The animation will now wait 1000 milliseconds instead of 3000 milliseconds.
//**3. What happens when the composable leaves the Composition, and what does isActive check?**
//When the composable leaves the Composition, the coroutine is cancelled and the while loop stops. `isActive` checks whether the coroutine is still running. If it has been cancelled, the loop will stop.
//The lecture's MiniComposition model shows the same behavior: when `effect(100)` is cancelled, its running effect stops.

//**Question 4 — LaunchedEffect with a constant key**
//`LaunchedEffect(true)` is suspicious because the key is always true, so the effect does not restart when other values, such as userId, change. It is similar to `while(true)` because it can keep running without responding to changes in the actual data.
//A constant key is appropriate when an effect should run only once when the composable enters the Composition, for example, waiting for a splash screen timeout.
//The correct code is:
// kotlin
//LaunchedEffect(userId) {
//    api.sendHello(userId)
//}
//Now, when `userId` changes, the old effect is cancelled and a new one starts with the latest userId.

//**Question 5 — rememberCoroutineScope**
//LaunchedEffect cannot be called inside a callback because it is a composable function and callbacks are not composable functions.
//`rememberCoroutineScope()` returns a CoroutineScope that allows us to launch coroutines from callbacks such as onClick. Its lifetime is tied to the Composition. When the composable leaves the Composition, the coroutine scope is cancelled.
//Correct version:
// kotlin
//val scope = rememberCoroutineScope()
//Button(onClick = {
//    scope.launch {
//        snackbarHostState.showSnackbar("Hi")
//    }
//}) {
//    Text("Show Snackbar")
//}
//`showSnackbar()` is a suspend function, so it must run inside a coroutine. This is why we use `scope.launch`.
//We use `LaunchedEffect` for work that starts because the composable appears, and `rememberCoroutineScope` for work that starts because the user performs an action.

//**Question 6 — rememberUpdatedState**
//An effect might call a stale (old) lambda because it captures the value that existed when the effect started. If the parent composable provides a new callback later, the running effect may still use the old callback.
//`rememberUpdatedState` solves this problem by keeping the latest callback available inside the effect without restarting it.
//It is wrong to make `onTimeout` the key of LaunchedEffect because every time the callback changes, the effect restarts and the 2-second waiting time starts again.
//The model output (`captured -> onTimeout v1`, `updatedState -> onTimeout v3`) proves that the captured value remains old, while `rememberUpdatedState` provides the latest callback, v3.

//**Question 7 — DisposableEffect**
//Cleanup is needed to remove the observer when it is no longer required. Without cleanup, the observer may remain registered and continue receiving events, causing a memory leak.
//The `onDispose` block must appear at the end of the `DisposableEffect` block. It is required to clean up resources when the effect ends or its key changes. Without it, the code does not compile.
//An empty `onDispose` is bad practice because it does not clean up anything. If no cleanup is required, other effects such as `LaunchedEffect` or `SideEffect` may be more suitable.
//Correct code:
// kotlin
//DisposableEffect(lifecycleOwner) {
//    val observer = LifecycleEventObserver { _, event ->
//        // Handle lifecycle events
//    }
//    lifecycleOwner.lifecycle.addObserver(observer)
//    onDispose {
//        lifecycleOwner.lifecycle.removeObserver(observer)
//    }
//}

//**Question 8 — DisposableEffect output**
//The complete console output is:
//A.addObserver(observer)
//A.removeObserver(observer)
//B.addObserver(observer)
//B.removeObserver(observer)
//**Why does the second screen("A") print nothing?**
//Because the owner is still "A". The key has not changed, so the existing effect continues without restarting.
//**When B arrives, what happens first?**
//The old observer for A is removed first. After that, the new observer for B is added.
//When `comp.leave()` is called, the observer for B is removed because the effect leaves the Composition.

//**Question 9 — SideEffect and analytics**
//`SideEffect` runs after every successful recomposition. It is used to publish Compose state to external objects or code that Compose does not manage.
//A direct call inside the composable body is dangerous because the composable may execute during a composition attempt that is later discarded. The external library could receive information even though that composition was not successfully applied.
//In the lecture's attempt model:
//- **Direct call, commits=false:** Analytics is called even though the composition is discarded.
//- **SideEffect, commits=false:** Analytics is not called because the composition was not successfully committed.
//- **SideEffect, commits=true:** Analytics is called after the successful composition.
//`SideEffect` does not take keys. It runs after every successful recomposition.

//**Question 10 — produceState**
//`produceState` is a Compose API that converts external data, such as Flow, LiveData or a network result, into Compose State. This allows the UI to observe changes and update automatically.
//The producer starts when the composable enters the Composition. It is cancelled when the composable leaves the Composition or when one of its keys changes.
//The returned State conflates values, meaning that if we set the same value again, it does not trigger unnecessary recomposition.
//The function `loadNetworkImage(url)` starts with a lowercase letter because it is a composable function that returns a value instead of directly emitting UI. Composable functions that return values should use lowercase names.

//**Question 11 — Implementing produceState**
//The function uses `remember` and `mutableStateOf` to create and keep the state. `LaunchedEffect` runs the producer coroutine.
//The function behaves like `LaunchedEffect` because the producer runs inside its coroutine. When the key changes, the old coroutine is cancelled and a new one starts with the same remembered state.
//Finally, the function returns the state as a read-only `State<T>` so that the UI can observe its value.

//**Question 12 — derivedStateOf**
//Reading `firstVisibleItemIndex` directly causes unnecessary recompositions because the index changes every time the user scrolls to another item.
//`derivedStateOf` solves this problem by calculating whether the index is greater than zero. The result is a Boolean value, so recomposition happens only when the result changes from false to true or from true to false.
//It is wrapped in `remember` to keep the derived state object across recompositions instead of creating a new one every time.
//For the indexes `[0, 0, 1, 2, 3, 4, 5, 3, 1, 0]`:
//- **Direct read:** 9 recompositions because there are 9 changes between consecutive indexes.
//- **derivedStateOf:** 3 recompositions because the Boolean result changes only three times: false to true, true to false, and false to true? Actually, following the given sequence, it changes twice: false to true at index 1 and true to false at the final index 0.

//**Question 14 — derivedStateOf**
//We should use `derivedStateOf` when the input values change frequently but the calculated result changes less often. It helps reduce unnecessary recompositions.
//We should NOT use `derivedStateOf` in these three cases:
//1. **Amplitudes are precomputed:** The values are already calculated, so there is no need to derive them again.
//2. **The waveform is static:** The waveform does not change, so derived state is unnecessary.
//3. **The waveform is updated manually with LaunchedEffect or animate*:** The values are already updated through an effect or animation, so `derivedStateOf` does not provide an important benefit.
//In these situations, `derivedStateOf` adds unnecessary overhead.
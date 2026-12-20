package com.example.pazig

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.Color
import com.example.pazig.ui.screens.*
import androidx.activity.viewModels
import com.example.pazig.ui.theme.PazigTheme
import com.example.pazig.viewmodel.WorkoutViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: WorkoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PazigTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // safeDrawingPadding: treść nie wchodzi pod pasek statusu, nawigację i klawiaturę
                    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                        AppNavigator(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigator(viewModel: WorkoutViewModel) {
    var currentScreen by remember { mutableStateOf("menu") }
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }
    var editingPlanId by remember { mutableStateOf<Long?>(null) }
    var plateCalculatorWeight by remember { mutableStateOf<Double?>(null) }

    if (currentScreen != "menu") {
        BackHandler {
            when (currentScreen) {
                "single_plan" -> currentScreen = "previous_plans"
                "edit_plan" -> currentScreen = "single_plan"
                else -> currentScreen = "menu"
            }
        }
    }

    when (currentScreen) {
        "menu" -> MainMenuScreen(
            onNavigateToAddPlan = { currentScreen = "add_plan" },
            onNavigateToDoEx = { currentScreen = "do_ex" },
            onNavigateToCalcMaxRep = { currentScreen = "calc_rep" },
            onNavigateToCalcPlates = {
                plateCalculatorWeight = null
                currentScreen = "calc_plates"
            },
            onNavigateToSeeProgress = { currentScreen = "see_progress" },
            onNavigateToGoals = { currentScreen = "goals" }
        )
        "add_plan" -> AddWorkoutPlanScreen(
            viewModel = viewModel,
            planId = null,
            onBack = { currentScreen = "menu" },
            onNavigateToPreviousPlans = { currentScreen = "previous_plans" }
        )
        "previous_plans" -> PreviousPlansScreen(
            viewModel = viewModel,
            onBack = { currentScreen = "menu" },
            onNavigateToPlanDetail = { planId ->
                selectedPlanId = planId
                currentScreen = "single_plan"
            }
        )
        "single_plan" -> {
            selectedPlanId?.let { id ->
                SinglePlanScreen(
                    planId = id,
                    viewModel = viewModel,
                    onBack = { currentScreen = "previous_plans" },
                    onNavigateToEditPlan = { planIdToEdit ->
                        editingPlanId = planIdToEdit
                        currentScreen = "edit_plan"
                    }
                )
            }
        }
        "edit_plan" -> {
            editingPlanId?.let { id ->
                AddWorkoutPlanScreen(
                    viewModel = viewModel,
                    planId = id,
                    onBack = { currentScreen = "single_plan" },
                    onNavigateToPreviousPlans = { currentScreen = "previous_plans" }
                )
            }
        }
        "do_ex" -> DoExercisesScreen(
            viewModel = viewModel,
            onBack = { currentScreen = "menu" }
        )
        "calc_rep" -> CalcMaxRep(
            onBack = { currentScreen = "menu" },
            onOpenPlatesWithWeight = { weight ->
                plateCalculatorWeight = weight
                currentScreen = "calc_plates"
            }
        )
        "calc_plates" -> CalcPlates(
            onBack = { currentScreen = "menu" },
            initialWeight = plateCalculatorWeight
        )
        "see_progress" -> SeeProgress(
            viewModel = viewModel,
            onBack = { currentScreen = "menu" }
        )
        "goals" -> GoalsScreen(
            viewModel = viewModel,
            onBack = { currentScreen = "menu" }
        )
    }
}
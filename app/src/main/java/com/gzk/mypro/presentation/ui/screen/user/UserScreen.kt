package com.gzk.mypro.presentation.ui.screen.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.room.util.TableInfo
import com.gzk.mypro.data.local.entity.UserEntity
import com.gzk.mypro.presentation.navigation.Screen
import com.gzk.mypro.presentation.ui.screen.floattab.AdvancedSwipeableTabLayout
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text

@Composable
fun UserScreen(
    navController: NavController,
    userViewModel: UserViewModel = hiltViewModel()
) {

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 头部点击演示：点击进入媒体查看页
        Text(
            text = "打开媒体查看页",
            modifier = Modifier
                .padding(16.dp)
                .clickable { navController.navigate(Screen.MediaViewer.route) }
        )
        Text(
            text = "打开媒体GPT5查看页",
            modifier = Modifier
                .padding(16.dp)
                .clickable { navController.navigate(Screen.MediaViewerGPT5.route) }
        )
        AdvancedSwipeableTabLayout()
    }

//    val users by userViewModel.allUsers.collectAsState(initial = emptyList())
//    var name by remember { mutableStateOf("") }
//    var age by remember { mutableStateOf("") }
//    var searchQuery by remember { mutableStateOf("") }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    ) {
//        // 添加用户表单
//        Card(
//            modifier = Modifier.fillMaxWidth(),
//            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//        ) {
//            Column(
//                modifier = Modifier.padding(16.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Text("添加新用户", style = MaterialTheme.typography.headlineSmall)
//
//                OutlinedTextField(
//                    value = name,
//                    onValueChange = { name = it },
//                    label = { Text("姓名") },
//                    modifier = Modifier.fillMaxWidth()
//                )
//
//                OutlinedTextField(
//                    value = age,
//                    onValueChange = { age = it },
//                    label = { Text("年龄") },
//                    modifier = Modifier.fillMaxWidth()
//                )
//
//                Button(
//                    onClick = {
//                        if (name.isNotEmpty() && age.isNotEmpty()) {
//                            userViewModel.insert(name, age.toInt())
//                            name = ""
//                            age = ""
//                        }
//                    },
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Text("添加用户")
//                }
//            }
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // 搜索框
//        OutlinedTextField(
//            value = searchQuery,
//            onValueChange = { searchQuery = it },
//            label = { Text("搜索用户") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        // 用户列表
//        LazyColumn(
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            items(
//                items = if (searchQuery.isEmpty()) users
//                else users.filter { it.name.contains(searchQuery, ignoreCase = true) },
//                key = { it.id }
//            ) { user ->
//                UserItem(
//                    user = user,
//                    onDelete = { userViewModel.delete(user) },
//                    onUpdate = { updatedUser ->
//                        userViewModel.update(updatedUser)
//                    }
//                )
//            }
//        }
//    }
}

@Composable
fun UserItem(
    user: UserEntity,
    onDelete: () -> Unit,
    onUpdate: (UserEntity) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user.name) }
    var editAge by remember { mutableStateOf(user.age.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("姓名") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editAge,
                    onValueChange = { editAge = it },
                    label = { Text("年龄") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (editName.isNotEmpty() && editAge.isNotEmpty()) {
                    onUpdate(user.copy(name = editName, age = editAge.toInt()))
                                isEditing = false
                            }
                        }
                    ) {
                        Text("保存")
                    }
                    Button(
                        onClick = { isEditing = false }
                    ) {
                        Text("取消")
                    }
                }
            } else {
                Text("姓名: ${user.name}", style = MaterialTheme.typography.bodyLarge)
                Text("年龄: ${user.age}", style = MaterialTheme.typography.bodyMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { isEditing = true }) {
                        Text("编辑")
                    }
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("删除")
                    }
                }
            }
        }
    }
}
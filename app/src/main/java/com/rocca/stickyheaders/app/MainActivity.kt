package com.rocca.stickyheaders.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.rocca.stickyheaders.LazyColumnWithStickyHeaders
import com.rocca.stickyheaders.app.theme.StickyHeadersTheme
import com.rocca.stickyheaders.exampleDataSource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StickyHeadersTheme {
                Content()
            }
        }
    }
}

@Composable
fun Content() {
    Scaffold { innerPadding ->
        LazyColumnWithStickyHeaders(
            items = exampleDataSource.items,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ContentPreview() {
    StickyHeadersTheme {
        Content()
    }
}
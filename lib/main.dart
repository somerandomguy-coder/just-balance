import 'package:flutter/material.dart';

import 'home_page.dart';

void main() => runApp(const JustBalanceApp());

class JustBalanceApp extends StatelessWidget {
  const JustBalanceApp({super.key});

  @override
  Widget build(BuildContext context) {
    ThemeData theme(Brightness brightness) => ThemeData(
      colorScheme: ColorScheme.fromSeed(
        seedColor: const Color(0xFF14532D),
        brightness: brightness,
      ),
    );
    return MaterialApp(
      title: 'Just Balance',
      debugShowCheckedModeBanner: false,
      theme: theme(Brightness.light),
      darkTheme: theme(Brightness.dark),
      home: const HomePage(),
    );
  }
}

package com.psiclin.front.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import edu.front.psi.clin.navigation.Route
import edu.front.psi.clin.ui.componentes.BotaoPadrao
import edu.front.psi.clin.ui.componentes.auth.AuthLayout
import edu.front.psi.clin.ui.componentes.auth.AuthTextField
import edu.front.psi.clin.ui.theme.Branco
import edu.front.psi.clin.ui.theme.TextoPrincipal
import edu.front.psi.clin.ui.theme.TextoSecundario
import edu.front.psi.clin.ui.theme.VerdeClinica
import edu.front.psi.clin.utils.MaskUtils
import psiclin_frontend.shared.generated.resources.Res
import psiclin_frontend.shared.generated.resources.visibility
import psiclin_frontend.shared.generated.resources.visibility_off
import org.jetbrains.compose.resources.painterResource

@Composable
fun RegistroScreen(
    onNavigate: (Route) -> Unit,
    onRegistrar: (nome: String, cpf: String, email: String, telefone: String, senha: String) -> Unit = { _, _, _, _, _ ->
        onNavigate(Route.Login)
    },
    isLoading: Boolean = false,
    errorMessage: String? = null,
    administradorExiste: Boolean = false,
    verificandoCadastro: Boolean = false
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }

    var senhaVisivel by remember { mutableStateOf(false) }
    var confirmarSenhaVisivel by remember { mutableStateOf(false) }

    val senhasDiferentes = confirmarSenha.isNotEmpty() && senha != confirmarSenha
    val formularioValido = nome.isNotBlank() &&
        cpf.filter { it.isDigit() }.length == 11 &&
        telefone.filter { it.isDigit() }.length in 10..11 &&
        MaskUtils.validarEmail(email.trim()) &&
        senha.isNotBlank() &&
        senha == confirmarSenha

    if (administradorExiste) {
        AuthLayout {
            Text(
                text = "Cadastro indisponível",
                style = MaterialTheme.typography.titleLarge,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Não é possível criar este usuário porque já existe um administrador cadastrado. Entre em contato com o administrador para solicitar o gerenciamento do seu perfil no sistema.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )

            Spacer(modifier = Modifier.height(24.dp))

            BotaoPadrao(
                texto = "Ir para login",
                onClick = { onNavigate(Route.Login) },
                containerColor = VerdeClinica,
                contentColor = Branco,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )
        }
        return
    }

    if (verificandoCadastro) {
        AuthLayout {
            CircularProgressIndicator(color = VerdeClinica)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Verificando disponibilidade do cadastro...", color = TextoSecundario)
        }
        return
    }

    AuthLayout {
        Text(
            text = "Crie sua conta",
            style = MaterialTheme.typography.titleLarge,
            color = TextoPrincipal
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Preencha os campos abaixo para se registrar",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthTextField(
            value = nome,
            onValueChange = { nome = it },
            label = "Nome completo",
            placeholder = "Digite seu nome"
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "E-mail",
            placeholder = "Digite seu e-mail"
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = senha,
            onValueChange = { senha = it },
            label = "Senha",
            placeholder = "Digite sua senha",
            visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                    Icon(
                        painter = painterResource(
                            if (senhaVisivel) Res.drawable.visibility else Res.drawable.visibility_off
                        ),
                        contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                        tint = VerdeClinica,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = confirmarSenha,
            onValueChange = { confirmarSenha = it },
            label = "Confirmar senha",
            placeholder = "Confirme sua senha",
            visualTransformation = if (confirmarSenhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmarSenhaVisivel = !confirmarSenhaVisivel }) {
                    Icon(
                        painter = painterResource(
                            if (confirmarSenhaVisivel) Res.drawable.visibility else Res.drawable.visibility_off
                        ),
                        contentDescription = if (confirmarSenhaVisivel) "Ocultar senha" else "Mostrar senha",
                        tint = VerdeClinica,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = cpf,
            onValueChange = { cpf = MaskUtils.aplicarMascaraCpf(it) },
            label = "CPF",
            placeholder = "Digite seu CPF"
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthTextField(
            value = telefone,
            onValueChange = { telefone = MaskUtils.aplicarMascaraTelefone(it) },
            label = "Telefone",
            placeholder = "Digite seu telefone"
        )

        Spacer(modifier = Modifier.height(24.dp))

        val erroExibido = if (senhasDiferentes) {
            "As senhas não coincidem."
        } else {
            errorMessage
        }

        erroExibido?.let { erro ->
            Text(
                text = erro,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        BotaoPadrao(
            texto = if (isLoading) "Registrando..." else "Registrar",
            onClick = {
                onRegistrar(nome.trim(), cpf.trim(), email.trim(), telefone.trim(), senha)
            },
            enabled = !isLoading && formularioValido,
            containerColor = VerdeClinica,
            contentColor = Branco,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Já tem uma conta? ",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )
            Text(
                text = "Faça login",
                modifier = Modifier.clickable {
                    onNavigate(Route.Login)
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = VerdeClinica
            )
        }
    }
}
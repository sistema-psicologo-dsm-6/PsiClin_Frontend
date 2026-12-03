package edu.front.psi.clin.ui.viewmodel

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.front.psi.clin.api.AuthAPI
import edu.front.psi.clin.api.SessionManager
import edu.front.psi.clin.api.httpClientManager
import edu.front.psi.clin.navigation.Route
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PrincipalViewModel(private val scope: CoroutineScope) : ViewModel() {

    private val _backstack = mutableStateListOf<Route>(Route.Login)
    val backstack: List<Route> get() = _backstack

    private val authAPI = AuthAPI(httpClientManager())

    var autenticado by mutableStateOf(false)
        private set

    var autenticando by mutableStateOf(false)
        private set

    var erroLogin by mutableStateOf<String?>(null)
        private set

    var registrando by mutableStateOf(false)
        private set

    var erroRegistro by mutableStateOf<String?>(null)
        private set

    var registroConcluido by mutableStateOf(false)
        private set

    var verificandoCadastro by mutableStateOf(false)
        private set

    var administradorExiste by mutableStateOf(false)
        private set

    val role: String?
        get() = SessionManager.role

    val usuarioConectado: String?
        get() = SessionManager.email

    val drawerState = DrawerState(DrawerValue.Closed)

    var mensagemNotificacao by mutableStateOf<String?>(null)
        private set

    fun fecharGaveta() {
        scope.launch {
            drawerState.close()
        }
    }

    fun abrirGaveta() {
        scope.launch {
            drawerState.open()
        }
    }

    fun definirRotaRaiz(rota: Route) {
        _backstack.clear()
        _backstack.add(rota)
    }

    fun navegarPara(rota: Route) {
        if (_backstack.lastOrNull() != rota) {
            _backstack.add(rota)
        }
    }

    fun abrirModulo(rota: Route) {
        if (_backstack.lastOrNull() == rota) return
        _backstack.clear()
        _backstack.add(Route.Dashboard)
        if (rota != Route.Dashboard) {
            _backstack.add(rota)
        }
    }

    fun voltar() {
        if (_backstack.size > 1) {
            _backstack.removeAt(_backstack.lastIndex)
        }
    }

    fun mostrarNotificacao(msg: String) {
        mensagemNotificacao = msg
        scope.launch {
            kotlinx.coroutines.delay(3500)
            if (mensagemNotificacao == msg) {
                mensagemNotificacao = null
            }
        }
    }

    fun login(email: String, senha: String) {
        if (autenticando) return

        viewModelScope.launch {
            autenticando = true
            erroLogin = null
            try {
                val resposta = authAPI.login(email.trim(), senha)
                SessionManager.iniciarSessao(resposta.accessToken, resposta.role, email.trim())
                autenticado = true
                definirRotaRaiz(Route.Dashboard)
            } catch (e: Exception) {
                SessionManager.encerrarSessao()
                erroLogin = e.message ?: "Não foi possível entrar. Tente novamente."
            } finally {
                autenticando = false
            }
        }
    }

    fun logout() {
        SessionManager.encerrarSessao()
        autenticado = false
        erroLogin = null
        erroRegistro = null
        registroConcluido = false
        definirRotaRaiz(Route.Login)
    }

    fun registrar(email: String, senha: String) {
        if (registrando) return

        viewModelScope.launch {
            registrando = true
            erroRegistro = null
            try {
                val resposta = authAPI.registrar(email.trim(), senha)
                registroConcluido = true
                mostrarNotificacao("Registro concluído com sucesso. Você pode fazer login agora.")
            } catch (e: Exception) {
                erroRegistro = e.message ?: "Não foi possível completar o registro. Tente novamente."
            } finally {
                registrando = false
            }
        }
    }

    fun registrar(nome: String, cpf: String, email: String, telefone: String, senha: String) {
        if (registrando) return

        viewModelScope.launch {
            registrando = true
            erroRegistro = null
            registroConcluido = false
            try {
                authAPI.signup(
                    nome = nome.trim(),
                    cpf = cpf.filter { it.isDigit() },
                    email = email.trim(),
                    telefone = telefone.filter { it.isDigit() },
                    senha = senha
                )
                registroConcluido = true
                erroLogin = "Conta criada com sucesso. Faça login para continuar."
            } catch (e: Exception) {
                erroRegistro = e.message ?: "Não foi possível concluir o registro. Tente novamente."
            } finally {
                registrando = false
            }
        }
    }

    fun verificarCadastro() {
        if (verificandoCadastro) return

        viewModelScope.launch {
            verificandoCadastro = true
            erroRegistro = null
            try {
                administradorExiste = authAPI.verificarAdministrador()
            } catch (e: Exception) {
                administradorExiste = false
                erroRegistro = e.message ?: "Não foi possível verificar se o cadastro está disponível."
            } finally {
                verificandoCadastro = false
            }
        }
    }
}
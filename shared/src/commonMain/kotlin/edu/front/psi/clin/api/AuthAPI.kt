package edu.front.psi.clin.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val senha: String
)

@Serializable
data class LoginResponse(
    @SerialName("token")
    val accessToken: String,
    val role: String
)

@Serializable
data class SignupRequest(
    val nome: String,
    val cpf: String,
    val email: String,
    val telefone: String,
    val senha: String,
    val ativo: Boolean = true
)

@Serializable
data class SignupStatusResponse(
    val administradorExiste: Boolean
)

class AuthAPI(private val httpClient: HttpClient) {
    suspend fun login(email: String, senha: String): LoginResponse {
        val response = try {
            httpClient.post("${ApiConfig.BASE_URL}/auth/signin") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email = email, senha = senha))
            }
        } catch (e: Throwable) {
            throw IllegalStateException(
                "Não foi possível conectar ao servidor em ${ApiConfig.BASE_URL}. " +
                    "Verifique se a API está ativa e se ela permite CORS para este endereço.",
                e
            )
        }

        if (response.status.value !in 200..299) {
            throw IllegalStateException("E-mail ou senha inválidos (${response.status.value}).")
        }

        val loginResponse = try {
            response.body<LoginResponse>()
        } catch (e: Throwable) {
            throw IllegalStateException("O servidor respondeu com dados inválidos.", e)
        }

        if (loginResponse.accessToken.isBlank()) {
            throw IllegalStateException("O servidor não retornou um token de acesso.")
        }
        if (!edu.front.psi.clin.security.PermissoesAcesso.roleConhecida(loginResponse.role)) {
            throw IllegalStateException("O servidor retornou um perfil de acesso inválido.")
        }

        return loginResponse
    }

    suspend fun signup(nome: String, cpf: String, email: String, telefone: String, senha: String) {
        val response = try {
            httpClient.post("${ApiConfig.BASE_URL}/auth/signup") {
                contentType(ContentType.Application.Json)
                setBody(
                    SignupRequest(
                        nome = nome,
                        cpf = cpf,
                        email = email,
                        telefone = telefone,
                        senha = senha
                    )
                )
            }
        } catch (e: Throwable) {
            throw IllegalStateException(
                "Não foi possível conectar ao servidor em ${ApiConfig.BASE_URL}. " +
                    "Verifique se a API está ativa e se ela permite CORS para este endereço.",
                e
            )
        }

        if (response.status.value == 409) {
            throw IllegalStateException("Não é possível criar este usuário porque já existe um administrador cadastrado. Entre em contato com o administrador para solicitar o gerenciamento do seu perfil no sistema.")
        }
        if (response.status.value == 400) {
            throw IllegalStateException("Dados inválidos. Confira nome, CPF, telefone e e-mail.")
        }
        if (response.status.value !in 200..299) {
            throw IllegalStateException("Não foi possível concluir o registro (${response.status.value}).")
        }
    }

    suspend fun registrar(email: String, senha: String) {
        signup(
            nome = "Administrador",
            cpf = "00000000000",
            email = email,
            telefone = "00000000000",
            senha = senha
        )
    }

    suspend fun verificarAdministrador(): Boolean {
        val response = try {
            httpClient.get("${ApiConfig.BASE_URL}/auth/signup/status")
        } catch (e: Throwable) {
            throw IllegalStateException("Não foi possível verificar a disponibilidade do cadastro.", e)
        }

        if (response.status.value !in 200..299) {
            throw IllegalStateException("Não foi possível verificar a disponibilidade do cadastro (${response.status.value}).")
        }

        return try {
            response.body<SignupStatusResponse>().administradorExiste
        } catch (e: Throwable) {
            throw IllegalStateException("O servidor respondeu com dados inválidos.", e)
        }
    }
}
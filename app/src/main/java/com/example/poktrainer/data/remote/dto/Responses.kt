import com.google.gson.annotations.SerializedName

data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    @SerializedName("pokemon_count")
    val pokemonCount: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
data class PokemonDto(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    val nombre: String,
    val tipo: String,
    val nivel: Int,
    @SerializedName("sprite_url")
    val spriteUrl: String?,
    val trainer: TrainerDto?  = null,
    @SerializedName("created_at")
    val createdAt: String? = null
){
    val tipos: List<String>
        get()= tipo.split(",")
            .map{ it.trim()}
            .filter{it.isNotEmpty()}
}
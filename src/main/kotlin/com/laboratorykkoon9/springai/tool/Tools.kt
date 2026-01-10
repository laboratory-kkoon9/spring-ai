package com.laboratorykkoon9.springai.tool

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.util.UriBuilder


@Service
class Tools(webClientBuilder: WebClient.Builder) {
    private val webClient = webClientBuilder.build()

    @Tool(description = "지역 이름을 받아 현재 날씨를 조회합니다.", returnDirect = true)
    fun getWeather(@ToolParam(description = "지역 이름") location: String): String? {
        return webClient.get().uri { uriBuilder: UriBuilder ->
            uriBuilder.scheme("https")
                .host("wttr.in").path(location.replace(" ", "+"))
                .queryParam("lang", "ko")
                .queryParam("format", "현재+%l의+날씨는+%C+상태이며,+기온은+%t,+체감+기온은+%f,+풍속은+%W,+습도는+%h,+강수량은+%p입니다")
                .build()
        }
            .retrieve().bodyToMono(String::class.java).log().block()
    }

    @Tool(description = "지역 이름을 받아 현재 3일간의 날씨와 천문 정보(달의 밝기, 달의 위상, 해/달의 뜨고 지는 시각) 를 조회합니다.")
    fun getWeatherDetails(@ToolParam(description = "지역 이름") location: String): WeatherResponse? {
        return webClient.get().uri { uriBuilder: UriBuilder ->
            uriBuilder.scheme("https")
                .host("wttr.in").path(location.replace(" ", "+"))
                .queryParam("lang", "ko")
                .queryParam("format", "j1") //json 출력으로 제공
                .build()
        }
            .retrieve().bodyToMono(WeatherResponse::class.java).log().block()
    }

    @JvmRecord
    data class WeatherResponse(
        @field:Schema(description = "일별(3일) 예보 정보 리스트") @param:Schema(description = "일별(3일) 예보 정보 리스트") val weather: List<WeatherForecast>
    )

    // 일별 예보 (hourly 제외)
    @JvmRecord
    data class WeatherForecast(
        @field:Schema(description = "천문 정보(일출, 일몰 등)") @param:Schema(description = "천문 정보(일출, 일몰 등)") val astronomy: List<Astronomy>,
        @field:Schema(description = "해당 날짜(yyyy-MM-dd)") @param:Schema(description = "해당 날짜(yyyy-MM-dd)") val date: String,
        @field:Schema(description = "평균 기온(섭씨)") @param:Schema(description = "평균 기온(섭씨)") val avgtempC: Int,
        @field:Schema(description = "평균 기온(화씨)") @param:Schema(description = "평균 기온(화씨)") val avgtempF: Int,
        @field:Schema(description = "최고 기온(섭씨)") @param:Schema(description = "최고 기온(섭씨)") val maxtempC: Int,
        @field:Schema(description = "최고 기온(화씨)") @param:Schema(description = "최고 기온(화씨)") val maxtempF: Int,
        @field:Schema(description = "최저 기온(섭씨)") @param:Schema(description = "최저 기온(섭씨)") val mintempC: Int,
        @field:Schema(description = "최저 기온(화씨)") @param:Schema(description = "최저 기온(화씨)") val mintempF: Int,
        @field:Schema(description = "일조 시간(시간 단위)") @param:Schema(description = "일조 시간(시간 단위)") val sunHour: Double,
        @field:Schema(description = "적설량(센티미터)") @param:Schema(description = "적설량(센티미터)") val totalSnow_cm: Double,
        @field:Schema(description = "자외선 지수") @param:Schema(description = "자외선 지수") val uvIndex: Int
    )

    // 천문 정보
    data class Astronomy(
        @field:Schema(description = "달 밝기(%)") @param:Schema(description = "달 밝기(%)") val moon_illumination: Int,
        @field:Schema(description = "달의 위상(예: Full Moon 등)") @param:Schema(description = "달의 위상(예: Full Moon 등)") val moon_phase: String,
        @field:Schema(description = "달 뜨는 시각") @param:Schema(description = "달 뜨는 시각") val moonrise: String,
        @field:Schema(description = "달 지는 시각") @param:Schema(description = "달 지는 시각") val moonset: String,
        @field:Schema(description = "해 뜨는 시각") @param:Schema(description = "해 뜨는 시각") val sunrise: String,
        @field:Schema(description = "해 지는 시각") @param:Schema(description = "해 지는 시각") val sunset: String
    )
}
package com.androidaccelerator.p10.ch03

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@OptIn(ExperimentalSerializationApi::class)
@Serializable data class TripV1(@ProtoNumber(1) val id: Int, @ProtoNumber(2) val city: String)

/** Good: a new number for the new field, and it has a default. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable data class TripV2(@ProtoNumber(1) val id: Int, @ProtoNumber(2) val city: String, @ProtoNumber(3) val nights: Int = 1)

/** ❌ Bad: number 2 was the city. Somebody has recycled it. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable data class TripRecycled(@ProtoNumber(1) val id: Int, @ProtoNumber(2) val hotel: String)

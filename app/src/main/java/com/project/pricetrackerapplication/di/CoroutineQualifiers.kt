package com.project.pricetrackerapplication.di

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named

val ApplicationScopeQualifier: Qualifier = named("ApplicationScope")

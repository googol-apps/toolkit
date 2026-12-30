package com.zs.compose.theme


import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * A motion scheme provides all the [FiniteAnimationSpec]s for a [MaterialTheme].
 *
 * Motion schemes are designed to create a harmonious motion for components in the app.
 *
 * There are two built-in schemes, a [standard] and an [expressive], that can be used as-is or
 * customized.
 *
 * You can customize the motion scheme for all components in the [MaterialTheme].
 */
@Immutable
public interface Motion {
    /**
     * A default spatial motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that may change the shape or bounds
     * of the component. For color or alpha animations use the `effects` equivalent which ensures a
     * "non-spatial" motion.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T>

    /**
     * A fast spatial motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that may change the shape or bounds
     * of the component. For color or alpha animations use the `effects` equivalent which ensures a
     * "non-spatial" motion.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> fastSpatialSpec(): FiniteAnimationSpec<T>

    /**
     * A slow spatial motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that may change the shape or bounds
     * of the component. For color or alpha animations use the `effects` equivalent which ensures a
     * "non-spatial" motion.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> slowSpatialSpec(): FiniteAnimationSpec<T>

    /**
     * A default effects motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that do not change the shape or
     * bounds of the component. For example, color animation.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T>

    /**
     * A fast effects motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that do not change the shape or
     * bounds of the component. For example, color animation.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> fastEffectsSpec(): FiniteAnimationSpec<T>

    /**
     * A slow effects motion [FiniteAnimationSpec].
     *
     * This motion spec is designed to be applied to animations that do not change the shape or
     * bounds of the component. For example, color animation.
     *
     * [T] is the generic data type that will be animated by the system, as long as the appropriate
     * [TwoWayConverter] for converting the data to and from an [AnimationVector] is supplied.
     */
    public fun <T> slowEffectsSpec(): FiniteAnimationSpec<T>

    @Suppress("UNCHECKED_CAST")
    private object StandardMotionImpl : Motion {
        private val defaultSpatialSpec =
            spring<Any>(
                dampingRatio = 0.9f,
                stiffness = 700f,
            )

        private val fastSpatialSpec =
            spring<Any>(
                dampingRatio = 0.9f,
                stiffness = 1400f,
            )

        private val slowSpatialSpec =
            spring<Any>(
                dampingRatio = 0.9f,
                stiffness = 300f,
            )

        private val defaultEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 1600f,
            )

        private val fastEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 3800f,
            )

        private val slowEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 800f,
            )

        override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> {
            return defaultSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> {
            return fastSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> {
            return slowSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> {
            return defaultEffectsSpec as FiniteAnimationSpec<T>
        }

        override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> {
            return fastEffectsSpec as FiniteAnimationSpec<T>
        }

        override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> {
            return slowEffectsSpec as FiniteAnimationSpec<T>
        }
    }

    @Suppress("UNCHECKED_CAST")
    private object ExpressiveMotionImpl : Motion {

        private val defaultSpatialSpec =
            spring<Any>(
                dampingRatio = 0.8f,
                stiffness = 380f,
            )

        private val fastSpatialSpec =
            spring<Any>(
                dampingRatio = 0.6f,
                stiffness = 800f,
            )

        private val slowSpatialSpec =
            spring<Any>(
                dampingRatio = 0.8f,
                stiffness = 200f,
            )

        private val defaultEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 1600f,
            )

        private val fastEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 3800f,
            )

        private val slowEffectsSpec =
            spring<Any>(
                dampingRatio = 1f,
                stiffness = 800f,
            )

        override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> {
            return defaultSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> {
            return fastSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> {
            return slowSpatialSpec as FiniteAnimationSpec<T>
        }

        override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> {
            return defaultEffectsSpec as FiniteAnimationSpec<T>
        }

        override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> {
            return fastEffectsSpec as FiniteAnimationSpec<T>
        }

        override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> {
            return slowEffectsSpec as FiniteAnimationSpec<T>
        }
    }


    companion {

        /**
         * Returns a standard Material motion scheme.
         *
         * The standard scheme is Material's basic motion scheme for utilitarian UI elements and
         * recurring interactions. It provides a linear motion feel.
         */
        @Suppress("UNCHECKED_CAST")
        fun standard(): Motion = StandardMotionImpl

        /**
         * Returns an expressive Material motion scheme.
         *
         * The expressive scheme is Material's recommended motion scheme for prominent UI elements
         * and hero interactions. It provides a visually engaging motion feel.
         */
        @Suppress("UNCHECKED_CAST")
        fun expressive(): Motion = ExpressiveMotionImpl
    }
}

val LocalMotion = staticCompositionLocalOf(){ Motion.standard() }

@OptIn(ExperimentalFoundationStyleApi::class)
val CommonStyleScope.motion get() = LocalMotion.currentValue

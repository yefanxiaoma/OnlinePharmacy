<template>
  <span class="countdown">
    {{ formattedTime }}
  </span>
</template>

<script>
export default {
  props: {
    value: { type: Number, required: true }, // 目标时间的时间戳
    format: { type: String, default: 'HH:mm:ss' }
  },
  data() {
    return {
      remaining: 0,
      timer: null
    }
  },
  computed: {
    formattedTime() {
      const hours = Math.floor(this.remaining / (1000 * 60 * 60))
      const minutes = Math.floor((this.remaining % (1000 * 60 * 60)) / (1000 * 60))
      const seconds = Math.floor((this.remaining % (1000 * 60)) / 1000)

      return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
    }
  },
  mounted() {
    this.startCountdown()
  },
  beforeDestroy() {
    this.clearTimer()
  },
  methods: {
    startCountdown() {
      this.clearTimer()
      this.updateRemaining()
      this.timer = setInterval(this.updateRemaining, 1000)
    },
    updateRemaining() {
      this.remaining = this.value - Date.now()
      if (this.remaining <= 0) {
        this.remaining = 0
        this.clearTimer()
        this.$emit('finish')
      }
    },
    clearTimer() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    }
  }
}
</script>

<style scoped>
.countdown {
  margin-left: 8px;
  font-size: 12px;
  color: #f56c6c; /* 红色表示紧急 */
}
</style>
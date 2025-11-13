<template>
  <div>
    <RadarColorCharts/>
    <div class="chart">
      <PieLayerRateCharts/>
    </div>
  </div>
</template>

<script>

import RadarColorCharts from "@/components/Echarts/RadarColorCharts.vue";
import PieLayerRateCharts from "@/components/Echarts/PieLayerRateCharts.vue";

export default {
  components: {PieLayerRateCharts, RadarColorCharts}
}
</script>


<style scoped lang="scss">
.chart {
  height: 35vh;
}
</style>

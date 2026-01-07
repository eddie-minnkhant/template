import type { DashboardSummaryDto, DashboardChartDataDto, DashboardSummary, DashboardChartData } from './dashboard.types'

/**
 * Map DTO to UI model
 */
export function mapDashboardSummary(dto: DashboardSummaryDto): DashboardSummary {
  return {
    totalUsers: dto.totalUsers,
    totalRevenue: dto.totalRevenue,
    activeProjects: dto.activeProjects,
    pendingTasks: dto.pendingTasks,
  }
}

/**
 * Map chart data DTO to UI model
 */
export function mapDashboardChartData(dto: DashboardChartDataDto[]): DashboardChartData[] {
  return dto.map((item) => ({
    date: new Date(item.date),
    value: item.value,
    label: item.label,
  }))
}


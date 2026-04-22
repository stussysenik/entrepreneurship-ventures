class PagesController < ApplicationController
  def computer_graphics
    render inertia: "ComputerGraphics"
  end

  def hardware
    render inertia: "Hardware"
  end

  def design_studio
    render inertia: "DesignStudio"
  end
end
